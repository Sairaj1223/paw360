package com.paw360.assistant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** One message in the chat about a pet, from the user or from the assistant. */
@Entity
@Table(name = "assistant_messages")
public class AssistantMessage {

    static final int MAX_LENGTH = 8000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long petId;

    @Column(nullable = false)
    private boolean fromUser;

    @Column(nullable = false, length = MAX_LENGTH)
    private String text;

    @Column(nullable = false)
    private boolean urgent;

    @Column(nullable = false)
    private boolean hasPhoto;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected AssistantMessage() {
        // Hibernate needs an empty constructor.
    }

    private AssistantMessage(Long petId, boolean fromUser, String text, boolean urgent, boolean hasPhoto) {
        this.petId = petId;
        this.fromUser = fromUser;
        this.text = text.length() <= MAX_LENGTH ? text : text.substring(0, MAX_LENGTH);
        this.urgent = urgent;
        this.hasPhoto = hasPhoto;
    }

    static AssistantMessage question(Long petId, String text, boolean hasPhoto) {
        return new AssistantMessage(petId, true, text, false, hasPhoto);
    }

    static AssistantMessage answer(Long petId, String text, boolean urgent) {
        return new AssistantMessage(petId, false, text, urgent, false);
    }

    public Long getId() { return id; }
    public boolean isFromUser() { return fromUser; }
    public String getText() { return text; }
    public boolean isUrgent() { return urgent; }
    public boolean isHasPhoto() { return hasPhoto; }
}
