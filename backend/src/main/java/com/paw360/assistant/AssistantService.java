package com.paw360.assistant;

import com.paw360.common.FileTypeChecker;
import com.paw360.medicine.MedicineService;
import com.paw360.pet.PetService;
import com.paw360.vaccination.VaccinationService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * The logic for the AI assistant. It is not @Transactional on purpose: an answer can take
 * many seconds, and a transaction would keep a database connection busy all that time.
 */
@Service
public class AssistantService {

    /** How many earlier messages the AI sees. More would cost more. */
    private static final int MEMORY = 10;

    private static final Logger log = LoggerFactory.getLogger(AssistantService.class);

    private final AssistantMessageRepository messages;
    private final PetService pets;
    private final MedicineService medicines;
    private final VaccinationService vaccinations;
    private final AiClient ai;
    private final int dailyLimit;

    public AssistantService(AssistantMessageRepository messages, PetService pets, MedicineService medicines,
            VaccinationService vaccinations, AiClient ai,
            @Value("${paw360.assistant.questions-per-day}") int dailyLimit) {
        this.messages = messages;
        this.pets = pets;
        this.medicines = medicines;
        this.vaccinations = vaccinations;
        this.ai = ai;
        this.dailyLimit = dailyLimit;
    }

    public ChatResponse getChat(Long ownerId, Long petId) {
        pets.checkOwner(ownerId, petId);
        return toResponse(ownerId, findMessages(petId));
    }

    public ChatResponse ask(Long ownerId, Long petId, String question, String photoText) {
        pets.checkOwner(ownerId, petId);
        byte[] photo = readPhoto(photoText);
        boolean looksUrgent = EmergencyChecker.looksUrgent(question);
        AiClient.Answer answer;
        try {
            answer = askAi(ownerId, petId, question, photo);
        } catch (ResponseStatusException e) {
            // In a possible emergency the owner always gets advice, even with no questions left.
            if (!looksUrgent) throw e;
            answer = new AiClient.Answer(EmergencyChecker.ADVICE, true);
        }
        boolean urgent = looksUrgent || answer.urgent();
        messages.saveAll(List.of(
                AssistantMessage.question(petId, question.trim(), photo != null),
                AssistantMessage.answer(petId, answer.text(), urgent)));
        return toResponse(ownerId, findMessages(petId));
    }

    public void clearChat(Long ownerId, Long petId) {
        pets.checkOwner(ownerId, petId);
        messages.deleteForPet(petId);
    }

    private AiClient.Answer askAi(Long ownerId, Long petId, String question, byte[] photo) {
        LocalDate today = LocalDate.now();
        if (messages.useQuestion(ownerId, today, dailyLimit) == 0) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "No questions left today");
        }
        String instructions = AssistantInstructions.write(pets.findOne(ownerId, petId),
                medicines.findForPet(ownerId, petId), vaccinations.findForPet(ownerId, petId));
        List<AssistantMessage> earlier = findMessages(petId);
        List<AiClient.Turn> conversation = new ArrayList<>(
                earlier.subList(Math.max(0, earlier.size() - MEMORY), earlier.size()).stream()
                        .map(m -> new AiClient.Turn(m.isFromUser(), textForAi(m))).toList());
        conversation.add(new AiClient.Turn(true, question.trim()));
        try {
            return ai.answer(instructions, conversation, photo);
        } catch (AiClient.NoAnswerException e) {
            log.warn("The assistant could not answer: {}", e.getMessage());
            messages.giveBackQuestion(ownerId, today);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "The assistant is busy");
        }
    }

    /** Photos are not stored, so the AI only learns that there was one. */
    private static String textForAi(AssistantMessage message) {
        return message.isHasPhoto()
                ? message.getText() + "\n[There was a photo here that you can no longer see.]"
                : message.getText();
    }

    /** Checks the real content, not just what the browser says it is. */
    private static byte[] readPhoto(String photoText) {
        if (photoText == null) return null;
        try {
            byte[] photo = Base64.getDecoder().decode(photoText);
            if (FileTypeChecker.findType(photo).filter("image/jpeg"::equals).isPresent()) return photo;
        } catch (IllegalArgumentException e) {
            // Not Base64: the answer below is the same.
        }
        throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "The photo must be a JPEG");
    }

    private List<AssistantMessage> findMessages(Long petId) {
        return messages.findTop50ByPetIdOrderByIdDesc(petId).reversed();
    }

    private ChatResponse toResponse(Long ownerId, List<AssistantMessage> chat) {
        int left = Math.max(0, dailyLimit - messages.countQuestions(ownerId, LocalDate.now()));
        return new ChatResponse(chat.stream().map(ChatResponse.Message::from).toList(), left);
    }
}
