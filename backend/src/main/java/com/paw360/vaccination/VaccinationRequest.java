package com.paw360.vaccination;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record VaccinationRequest(
        @NotBlank @Size(max = 100) String vaccineName,
        @PastOrPresent LocalDate givenOn,
        LocalDate nextDueOn,
        @Size(max = 500) String notes) {
}
