package com.paw360.notification;

import java.time.LocalDate;

/** One vaccine that needs a reminder, with the details for the email. */
public record DueVaccine(
        Long vaccinationId,
        String vaccineName,
        LocalDate dueOn,
        String petName,
        String ownerName,
        String ownerEmail) {
}
