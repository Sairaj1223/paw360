package com.paw360.vaccination;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.LocalDate;

/** Sent when a dose that was due has now been given. */
public record DoseGivenRequest(@NotNull @PastOrPresent LocalDate givenOn, LocalDate nextDueOn) {
}
