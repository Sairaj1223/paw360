package com.paw360.notification;

import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/** Decides when reminders are sent: every morning, and when the backend starts. */
@Configuration
@EnableScheduling
public class ReminderJob {

    private static final Logger log = LoggerFactory.getLogger(ReminderJob.class);

    private final ReminderService service;
    private final boolean emailIsSetUp;

    public ReminderJob(ReminderService service, @Value("${spring.mail.username}") String username) {
        this.service = service;
        this.emailIsSetUp = !username.isBlank();
    }

    /** The start-up run catches up if the backend was off at 9 in the morning. */
    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(cron = "0 0 9 * * *", zone = "Asia/Kolkata")
    public void run() {
        if (!emailIsSetUp) {
            log.info("Email reminders are off, because MAIL_USERNAME is not set");
            return;
        }
        log.info("Email reminders sent: {}", service.sendWaiting(LocalDate.now()));
    }
}
