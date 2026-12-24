package com.paw360.pet;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

/** The data a user sends when adding or editing a pet. */
public record PetRequest(
        @NotBlank @Size(max = 80) String name,
        @NotNull Species species,
        @Size(max = 80) String breed,
        @NotNull Gender gender,
        @PastOrPresent LocalDate dateOfBirth,
        @Positive @Digits(integer = 3, fraction = 2) BigDecimal weightKg,
        @Size(max = 1000) String notes) {
}
