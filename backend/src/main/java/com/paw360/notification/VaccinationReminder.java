package com.paw360.notification;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

/** A note that one reminder was sent. */
@Entity
@Table(name = "vaccination_reminders")
public class VaccinationReminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long vaccinationId;

    @Column(nullable = false)
    private LocalDate dueOn;

    @Column(nullable = false)
    private boolean overdue;

    @Column(nullable = false)
    private Instant sentAt = Instant.now();

    protected VaccinationReminder() {
        // Hibernate needs an empty constructor.
    }

    public VaccinationReminder(Long vaccinationId, LocalDate dueOn, boolean overdue) {
        this.vaccinationId = vaccinationId;
        this.dueOn = dueOn;
        this.overdue = overdue;
    }
}
