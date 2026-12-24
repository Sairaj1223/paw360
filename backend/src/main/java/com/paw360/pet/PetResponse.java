package com.paw360.pet;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;

/** The data we send back. Age is calculated here, so it is never out of date. */
public record PetResponse(
        Long id,
        String name,
        Species species,
        String breed,
        Gender gender,
        LocalDate dateOfBirth,
        Long ageInMonths,
        BigDecimal weightKg,
        String notes) {

    static PetResponse from(Pet pet) {
        LocalDate born = pet.getDateOfBirth();
        Long ageInMonths = born == null ? null : Period.between(born, LocalDate.now()).toTotalMonths();
        return new PetResponse(pet.getId(), pet.getName(), pet.getSpecies(), pet.getBreed(),
                pet.getGender(), born, ageInMonths, pet.getWeightKg(), pet.getNotes());
    }
}
