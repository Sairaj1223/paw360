package com.paw360.record;

import java.time.LocalDate;

public record MedicalRecordResponse(
        Long id,
        String title,
        RecordType type,
        LocalDate recordDate,
        String fileName,
        Long sizeBytes) {

    static MedicalRecordResponse from(MedicalRecord r) {
        return new MedicalRecordResponse(r.getId(), r.getTitle(), r.getType(), r.getRecordDate(),
                r.getFileName(), r.getSizeBytes());
    }
}
