package com.paw360.medicine;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record MedicineRequest(
        @NotBlank @Size(max = 100) String medicineName,
        @NotBlank @Size(max = 50) String dose,
        @NotNull @Min(1) @Max(24) Integer timesPerDay,
        @NotNull LocalDate startDate,
        LocalDate endDate,
        @Size(max = 200) String instructions) {
}
