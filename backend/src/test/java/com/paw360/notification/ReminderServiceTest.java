package com.paw360.notification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.paw360.auth.AppUser;
import com.paw360.auth.UserRepository;
import com.paw360.pet.Gender;
import com.paw360.pet.PetRequest;
import com.paw360.pet.PetService;
import com.paw360.pet.Species;
import com.paw360.vaccination.VaccinationRequest;
import com.paw360.vaccination.VaccinationService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.MailSendException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.transaction.annotation.Transactional;

/** Uses your local database. @Transactional removes the test data after each test. */
@SpringBootTest
@Transactional
class ReminderServiceTest {

    private static final String PRIYA = "priya@test.example";

    private final LocalDate today = LocalDate.now();
    private final FakeMailSender mail = new FakeMailSender();

    @Autowired
    private VaccinationReminderRepository reminders;
    @Autowired
    private VaccinationService vaccinations;
    @Autowired
    private PetService pets;
    @Autowired
    private UserRepository users;

    private ReminderService service;
    private Long pet;
    private Long owner;

    @BeforeEach
    void setUp() {
        service = new ReminderService(reminders, mail, "paw360@test.example", "http://localhost:3000");
        AppUser user = new AppUser("Priya", PRIYA, "not-a-real-hash");
        user.setEmailReminders(true);
        user.setEmailVerified(true);
        owner = users.saveAndFlush(user).getId();
        pet = pets.create(owner, new PetRequest("Bruno", Species.DOG, null, Gender.MALE, null, null, null)).id();
    }

    @Test
    void oneEmailListsEverythingInTheNextSevenDays() {
        add("Rabies", today.minusDays(1));
        add("DHPP", today.plusDays(7));
        add("Leptospirosis", today.plusDays(8));

        service.sendWaiting(today);

        assertEquals(1, toPriya().size());
        String text = toPriya().getFirst().getText();
        assertTrue(text.contains("Bruno: Rabies was due on"));
        assertTrue(text.contains("Bruno: DHPP is due on"));
        assertFalse(text.contains("Leptospirosis"));
    }

    @Test
    void eachVaccineGetsOneReminderBeforeAndOneAfter() {
        add("Rabies", today.plusDays(3));

        service.sendWaiting(today);
        service.sendWaiting(today.plusDays(1));
        assertEquals(1, toPriya().size());

        service.sendWaiting(today.plusDays(4));
        service.sendWaiting(today.plusDays(5));
        assertEquals(2, toPriya().size());
    }

    @Test
    void usersWhoTurnedEmailsOffGetNothing() {
        add("Rabies", today);
        AppUser user = users.findById(owner).orElseThrow();
        user.setEmailReminders(false);
        users.saveAndFlush(user);

        service.sendWaiting(today);

        assertEquals(0, toPriya().size());
    }

    @Test
    void unconfirmedEmailsGetNothing() {
        add("Rabies", today);
        AppUser user = users.findById(owner).orElseThrow();
        user.setEmailVerified(false);
        users.saveAndFlush(user);

        service.sendWaiting(today);

        assertEquals(0, toPriya().size());
    }

    @Test
    void failedEmailsAreTriedAgain() {
        add("Rabies", today);
        mail.broken = true;
        service.sendWaiting(today);
        mail.broken = false;
        service.sendWaiting(today);

        assertEquals(1, toPriya().size());
    }

    private void add(String name, LocalDate dueOn) {
        vaccinations.create(owner, pet, new VaccinationRequest(name, null, dueOn, null));
    }

    private List<SimpleMailMessage> toPriya() {
        return mail.sent.stream().filter(email -> PRIYA.equals(email.getTo()[0])).toList();
    }

    /** Remembers emails instead of sending them. */
    private static class FakeMailSender implements MailSender {

        private final List<SimpleMailMessage> sent = new ArrayList<>();
        private boolean broken;

        @Override
        public void send(SimpleMailMessage... emails) {
            if (broken) throw new MailSendException("The mail server is not available");
            sent.addAll(List.of(emails));
        }
    }
}
