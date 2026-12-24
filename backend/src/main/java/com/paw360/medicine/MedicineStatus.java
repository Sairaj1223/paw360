package com.paw360.medicine;

import java.time.LocalDate;

public enum MedicineStatus {
    ACTIVE, UPCOMING, FINISHED;

    static MedicineStatus of(LocalDate startDate, LocalDate endDate, LocalDate today) {
        if (startDate.isAfter(today)) return UPCOMING;
        if (endDate != null && endDate.isBefore(today)) return FINISHED;
        return ACTIVE; // The start and end days both count.
    }
}
