package com.paw360.vaccination;

import java.time.LocalDate;

public enum VaccinationStatus {
    OVERDUE, DUE_SOON, UP_TO_DATE, NO_DUE_DATE;

    /** "Due soon" means within this many days. */
    static final int SOON_DAYS = 30;

    static VaccinationStatus of(LocalDate nextDueOn, LocalDate today) {
        if (nextDueOn == null) return NO_DUE_DATE;
        if (nextDueOn.isBefore(today)) return OVERDUE;
        if (!nextDueOn.isAfter(today.plusDays(SOON_DAYS))) return DUE_SOON;
        return UP_TO_DATE;
    }
}
