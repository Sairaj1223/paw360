package com.paw360.record;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

/** The upload form: the details and the file together. */
public record MedicalRecordRequest(
        @NotBlank @Size(max = 100) String title,
        @NotNull RecordType type,
        @NotNull @PastOrPresent @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate recordDate,
        @NotNull MultipartFile file) {
}
