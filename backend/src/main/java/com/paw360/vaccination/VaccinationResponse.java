package com.paw360.vaccination;

import java.time.LocalDate;

/** The status is worked out from today's date every time, so it is never out of date. */
public record VaccinationResponse(
        Long id,
        Long petId,
        String vaccineName,
        LocalDate givenOn,
        LocalDate nextDueOn,
        VaccinationStatus status,
        String notes) {

    static VaccinationResponse from(Vaccination v) {
        return new VaccinationResponse(v.getId(), v.getPetId(), v.getVaccineName(), v.getGivenOn(),
                v.getNextDueOn(), VaccinationStatus.of(v.getNextDueOn(), LocalDate.now()), v.getNotes());
    }
}
