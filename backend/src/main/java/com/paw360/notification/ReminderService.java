package com.paw360.notification;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Service;

/** Emails each user one message with all their vaccines that need a reminder. */
@Service
public class ReminderService {

    static final int DAYS_BEFORE = 7;

    private static final Logger log = LoggerFactory.getLogger(ReminderService.class);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

    private final VaccinationReminderRepository reminders;
    private final MailSender mailSender;
    private final String from;
    private final String websiteUrl;

    public ReminderService(VaccinationReminderRepository reminders, MailSender mailSender,
            @Value("${spring.mail.username}") String from,
            @Value("${paw360.website-url}") String websiteUrl) {
        this.reminders = reminders;
        this.mailSender = mailSender;
        this.from = from;
        this.websiteUrl = websiteUrl;
    }

    /** Returns how many emails were sent. */
    public int sendWaiting(LocalDate today) {
        Map<String, List<DueVaccine>> byOwner = reminders.findWaiting(today, today.plusDays(DAYS_BEFORE)).stream()
                .collect(Collectors.groupingBy(DueVaccine::ownerEmail, LinkedHashMap::new, Collectors.toList()));
        int sent = 0;
        for (List<DueVaccine> vaccines : byOwner.values()) {
            try {
                mailSender.send(writeEmail(vaccines, today));
            } catch (MailException e) {
                // Nothing is saved for this user, so the next run tries again.
                log.warn("Could not send a reminder email: {}", e.getMessage());
                continue;
            }
            reminders.saveAll(vaccines.stream()
                    .map(v -> new VaccinationReminder(v.vaccinationId(), v.dueOn(), v.dueOn().isBefore(today)))
                    .toList());
            sent++;
        }
        return sent;
    }

    private SimpleMailMessage writeEmail(List<DueVaccine> vaccines, LocalDate today) {
        String list = vaccines.stream().map(v -> writeLine(v, today)).collect(Collectors.joining("\n"));
        SimpleMailMessage email = new SimpleMailMessage();
        email.setFrom(from);
        email.setTo(vaccines.getFirst().ownerEmail());
        email.setSubject("Paw360: vaccine reminder");
        email.setText("""
                Hi %s,

                These vaccines need your attention:

                %s

                Please check with your vet, then update the date in Paw360:
                %s/pets

                You can turn off these emails on the same page.
                """.formatted(vaccines.getFirst().ownerName(), list, websiteUrl));
        return email;
    }

    private static String writeLine(DueVaccine v, LocalDate today) {
        String when = v.dueOn().isBefore(today) ? "was due on " : "is due on ";
        return "- " + v.petName() + ": " + v.vaccineName() + " " + when + v.dueOn().format(DATE);
    }
}
