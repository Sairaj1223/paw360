package com.paw360.vaccination;

import com.paw360.common.NotFoundException;
import com.paw360.pet.PetService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** The logic for vaccinations. Every method first checks that the pet belongs to the user. */
@Service
@Transactional(readOnly = true)
public class VaccinationService {

    private final VaccinationRepository vaccinations;
    private final PetService pets;

    public VaccinationService(VaccinationRepository vaccinations, PetService pets) {
        this.vaccinations = vaccinations;
        this.pets = pets;
    }

    public List<VaccinationResponse> findForPet(Long ownerId, Long petId) {
        pets.checkOwner(ownerId, petId);
        return vaccinations.findForPet(petId).stream().map(VaccinationResponse::from).toList();
    }

    public List<VaccinationResponse> findDue(Long ownerId) {
        LocalDate until = LocalDate.now().plusDays(VaccinationStatus.SOON_DAYS);
        return vaccinations.findDue(ownerId, until).stream().map(VaccinationResponse::from).toList();
    }

    @Transactional
    public VaccinationResponse create(Long ownerId, Long petId, VaccinationRequest request) {
        pets.checkOwner(ownerId, petId);
        Vaccination vaccination = new Vaccination(petId);
        copy(request, vaccination);
        return VaccinationResponse.from(vaccinations.save(vaccination));
    }

    @Transactional
    public VaccinationResponse update(Long ownerId, Long petId, Long id, VaccinationRequest request) {
        Vaccination vaccination = getVaccination(ownerId, petId, id);
        copy(request, vaccination);
        return VaccinationResponse.from(vaccination);
    }

    /**
     * Records a dose that was due. The earlier dose stays in the history without a due date,
     * and the new dose becomes its own record. @Transactional saves both changes or neither.
     */
    @Transactional
    public VaccinationResponse markGiven(Long ownerId, Long petId, Long id, DoseGivenRequest request) {
        Vaccination due = getVaccination(ownerId, petId, id);
        if (due.getNextDueOn() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No dose is due for this record");
        }
        checkDates(request.givenOn(), request.nextDueOn());

        if (due.getGivenOn() == null) { // It was only planned, so fill in the same record.
            due.setGivenOn(request.givenOn());
            due.setNextDueOn(request.nextDueOn());
            return VaccinationResponse.from(due);
        }

        if (request.givenOn().isBefore(due.getGivenOn())) {
            throw badRequest("The new dose cannot be before the last one");
        }
        due.setNextDueOn(null);
        Vaccination newDose = new Vaccination(petId);
        newDose.setVaccineName(due.getVaccineName());
        newDose.setGivenOn(request.givenOn());
        newDose.setNextDueOn(request.nextDueOn());
        return VaccinationResponse.from(vaccinations.save(newDose));
    }

    @Transactional
    public void delete(Long ownerId, Long petId, Long id) {
        vaccinations.delete(getVaccination(ownerId, petId, id));
    }

    private Vaccination getVaccination(Long ownerId, Long petId, Long id) {
        pets.checkOwner(ownerId, petId);
        return vaccinations.findByIdAndPetId(id, petId)
                .orElseThrow(() -> new NotFoundException("Vaccination not found"));
    }

    private void copy(VaccinationRequest request, Vaccination vaccination) {
        checkDates(request.givenOn(), request.nextDueOn());
        vaccination.setVaccineName(request.vaccineName().trim());
        vaccination.setGivenOn(request.givenOn());
        vaccination.setNextDueOn(request.nextDueOn());
        vaccination.setNotes(request.notes());
    }

    private static void checkDates(LocalDate givenOn, LocalDate nextDueOn) {
        if (givenOn == null && nextDueOn == null) {
            throw badRequest("Add at least one date");
        }
        if (givenOn != null && nextDueOn != null && !nextDueOn.isAfter(givenOn)) {
            throw badRequest("The next dose must be after the last one");
        }
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
