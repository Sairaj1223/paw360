package com.paw360.vaccination;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.paw360.auth.AppUser;
import com.paw360.auth.UserRepository;
import com.paw360.common.NotFoundException;
import com.paw360.pet.Gender;
import com.paw360.pet.PetRequest;
import com.paw360.pet.PetService;
import com.paw360.pet.Species;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Uses your local database. @Transactional removes the test data after each test. */
@SpringBootTest
@Transactional
class VaccinationServiceTest {

    private final LocalDate today = LocalDate.now();

    @Autowired
    private VaccinationService service;
    @Autowired
    private PetService pets;
    @Autowired
    private UserRepository users;

    @Test
    void statusDependsOnTheDueDate() {
        assertEquals(VaccinationStatus.NO_DUE_DATE, VaccinationStatus.of(null, today));
        assertEquals(VaccinationStatus.OVERDUE, VaccinationStatus.of(today.minusDays(1), today));
        assertEquals(VaccinationStatus.DUE_SOON, VaccinationStatus.of(today, today));
        assertEquals(VaccinationStatus.DUE_SOON, VaccinationStatus.of(today.plusDays(30), today));
        assertEquals(VaccinationStatus.UP_TO_DATE, VaccinationStatus.of(today.plusDays(31), today));
    }

    @Test
    void givingADoseKeepsTheHistory() {
        Long owner = newUser("priya@test.example");
        Long pet = newPet(owner);
        Long id = add(owner, pet, today.minusYears(1), today.minusDays(2)).id();
        assertEquals(1, service.findDue(owner).size());

        service.markGiven(owner, pet, id, new DoseGivenRequest(today, today.plusYears(1)));

        List<VaccinationResponse> all = service.findForPet(owner, pet);
        assertEquals(List.of(VaccinationStatus.UP_TO_DATE, VaccinationStatus.NO_DUE_DATE),
                all.stream().map(VaccinationResponse::status).toList());
        assertEquals(0, service.findDue(owner).size());
    }

    @Test
    void givingAPlannedDoseUpdatesTheSameRecord() {
        Long owner = newUser("priya@test.example");
        Long pet = newPet(owner);
        Long id = add(owner, pet, null, today).id();

        service.markGiven(owner, pet, id, new DoseGivenRequest(today, null));

        assertEquals(1, service.findForPet(owner, pet).size());
    }

    @Test
    void wrongDatesAreRejected() {
        Long owner = newUser("priya@test.example");
        Long pet = newPet(owner);
        assertThrows(ResponseStatusException.class, () -> add(owner, pet, null, null));
        assertThrows(ResponseStatusException.class, () -> add(owner, pet, today, today));
    }

    @Test
    void otherUsersCannotReachThem() {
        Long priya = newUser("priya@test.example");
        Long rahul = newUser("rahul@test.example");
        Long pet = newPet(priya);
        Long id = add(priya, pet, null, today).id();
        Long rahulsPet = newPet(rahul);

        assertEquals(0, service.findDue(rahul).size());
        assertThrows(NotFoundException.class, () -> service.findForPet(rahul, pet));
        assertThrows(NotFoundException.class, () -> service.delete(rahul, pet, id));
        assertThrows(NotFoundException.class, () -> service.delete(rahul, rahulsPet, id));
        assertThrows(NotFoundException.class, () -> add(rahul, pet, null, today));
    }

    private VaccinationResponse add(Long owner, Long pet, LocalDate givenOn, LocalDate nextDueOn) {
        return service.create(owner, pet, new VaccinationRequest("Rabies", givenOn, nextDueOn, null));
    }

    private Long newUser(String email) {
        return users.saveAndFlush(new AppUser("Test", email, "not-a-real-hash")).getId();
    }

    private Long newPet(Long owner) {
        return pets.create(owner, new PetRequest("Bruno", Species.DOG, null, Gender.MALE, null, null, null)).id();
    }
}
