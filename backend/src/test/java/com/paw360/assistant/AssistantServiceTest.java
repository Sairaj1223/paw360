package com.paw360.assistant;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.paw360.auth.AppUser;
import com.paw360.auth.UserRepository;
import com.paw360.common.NotFoundException;
import com.paw360.medicine.MedicineRequest;
import com.paw360.medicine.MedicineService;
import com.paw360.pet.Gender;
import com.paw360.pet.PetRequest;
import com.paw360.pet.PetService;
import com.paw360.pet.Species;
import com.paw360.vaccination.VaccinationService;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Uses your local database, but a pretend AI. @Transactional removes the test data after each test. */
@SpringBootTest
@Transactional
class AssistantServiceTest {

    private static final int LIMIT = 2;

    private final FakeAi ai = new FakeAi();

    @Autowired
    private AssistantMessageRepository messages;
    @Autowired
    private PetService pets;
    @Autowired
    private MedicineService medicines;
    @Autowired
    private VaccinationService vaccinations;
    @Autowired
    private UserRepository users;

    private AssistantService service;
    private Long owner;
    private Long pet;

    @BeforeEach
    void setUp() {
        service = new AssistantService(messages, pets, medicines, vaccinations, ai, LIMIT);
        owner = newUser("priya@test.example");
        pet = pets.create(owner, new PetRequest("Bruno", Species.DOG, "Labrador", Gender.MALE, null, null, null)).id();
    }

    @Test
    void theAiGetsFactsAndEarlierMessagesButNoNames() {
        medicines.create(owner, pet, new MedicineRequest("Amoxicillin", "1 tablet", 2, LocalDate.now(), null, null));
        service.ask(owner, pet, "How often should I brush him?", null);
        service.ask(owner, pet, "And bathe?", null);

        assertTrue(ai.instructions.contains("Labrador"));
        assertTrue(ai.instructions.contains("Amoxicillin (1 tablet, 2 a day)"));
        assertFalse(ai.instructions.contains("Bruno"));
        assertFalse(ai.instructions.contains("Priya"));
        assertEquals(List.of("How often should I brush him?", "An answer", "And bathe?"),
                ai.conversation.stream().map(AiClient.Turn::text).toList());
    }

    @Test
    void theDailyLimitWorks() {
        assertEquals(1, service.ask(owner, pet, "One", null).questionsLeft());
        assertEquals(0, service.ask(owner, pet, "Two", null).questionsLeft());
        assertThrows(ResponseStatusException.class, () -> service.ask(owner, pet, "Three", null));
        assertEquals(4, service.getChat(owner, pet).messages().size());
    }

    @Test
    void failedQuestionsDoNotCount() {
        ai.broken = true;
        assertThrows(ResponseStatusException.class, () -> service.ask(owner, pet, "One", null));
        assertEquals(LIMIT, service.getChat(owner, pet).questionsLeft());
        assertEquals(0, service.getChat(owner, pet).messages().size());
    }

    @Test
    void emergenciesAlwaysGetAdvice() {
        ai.broken = true;
        ChatResponse.Message answer = service.ask(owner, pet, "He ate chocolate, what now?", null).messages().getLast();
        assertTrue(answer.urgent());
        assertEquals(EmergencyChecker.ADVICE, answer.text());

        ai.broken = false; // The AI says "not urgent", but our own check still warns.
        assertTrue(service.ask(owner, pet, "He can\u2019t breathe", null).messages().getLast().urgent());
        assertFalse(service.ask(owner, pet, "Which brush is best?", null).messages().getLast().urgent());
        assertTrue(service.ask(owner, pet, "He had a seizure", null).messages().getLast().urgent()); // No questions left.
    }

    @Test
    void photosReachTheAiButAreNotStored() {
        byte[] jpeg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1, 2, 3};
        String photo = Base64.getEncoder().encodeToString(jpeg);

        assertTrue(service.ask(owner, pet, "What is this?", photo).messages().getFirst().hasPhoto());
        assertArrayEquals(jpeg, ai.photo);

        service.ask(owner, pet, "And now?", null);
        assertNull(ai.photo);
        assertTrue(ai.conversation.getFirst().text().contains("photo here that you can no longer see"));
    }

    @Test
    void otherFilesAreRejected() {
        String notAPhoto = Base64.getEncoder().encodeToString("<script>".getBytes(StandardCharsets.US_ASCII));
        assertThrows(ResponseStatusException.class, () -> service.ask(owner, pet, "What is this?", notAPhoto));
        assertThrows(ResponseStatusException.class, () -> service.ask(owner, pet, "What is this?", "%%%"));
        assertEquals(LIMIT, service.getChat(owner, pet).questionsLeft());
    }

    @Test
    void otherUsersCannotReachTheChat() {
        Long rahul = newUser("rahul@test.example");
        assertThrows(NotFoundException.class, () -> service.getChat(rahul, pet));
        assertThrows(NotFoundException.class, () -> service.ask(rahul, pet, "He can't breathe", null));
        assertThrows(NotFoundException.class, () -> service.clearChat(rahul, pet));
    }

    private Long newUser(String email) {
        return users.saveAndFlush(new AppUser("Priya", email, "not-a-real-hash")).getId();
    }

    private static class FakeAi implements AiClient {

        private String instructions;
        private List<Turn> conversation;
        private boolean broken;
        private byte[] photo;

        @Override
        public Answer answer(String instructions, List<Turn> conversation, byte[] photo) {
            this.photo = photo;
            this.instructions = instructions;
            this.conversation = List.copyOf(conversation);
            if (broken) throw new NoAnswerException("busy");
            return new Answer("An answer", false);
        }
    }
}
