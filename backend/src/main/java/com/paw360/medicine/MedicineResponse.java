package com.paw360.medicine;

import java.time.LocalDate;

public record MedicineResponse(
        Long id,
        Long petId,
        String medicineName,
        String dose,
        Integer timesPerDay,
        LocalDate startDate,
        LocalDate endDate,
        MedicineStatus status,
        String instructions) {

    static MedicineResponse from(Medicine m) {
        return new MedicineResponse(m.getId(), m.getPetId(), m.getMedicineName(), m.getDose(),
                m.getTimesPerDay(), m.getStartDate(), m.getEndDate(),
                MedicineStatus.of(m.getStartDate(), m.getEndDate(), LocalDate.now()), m.getInstructions());
    }
}
