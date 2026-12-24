package com.paw360.medicine;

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
class MedicineServiceTest {

    private final LocalDate today = LocalDate.now();

    @Autowired
    private MedicineService service;
    @Autowired
    private PetService pets;
    @Autowired
    private UserRepository users;

    @Test
    void onlyActiveMedicinesAreForToday() {
        Long owner = newUser("priya@test.example");
        Long pet = newPet(owner);
        add(owner, pet, "Finished", today.minusDays(5), today.minusDays(1));
        add(owner, pet, "Upcoming", today.plusDays(1), null);
        add(owner, pet, "Last day", today.minusDays(5), today);
        add(owner, pet, "For life", today, null);

        assertEquals(List.of("For life", "Last day"), names(service.findToday(owner)));
        assertEquals(List.of("For life", "Last day", "Upcoming", "Finished"),
                names(service.findForPet(owner, pet)));
    }

    @Test
    void endDateCannotBeBeforeStartDate() {
        Long owner = newUser("priya@test.example");
        Long pet = newPet(owner);
        assertThrows(ResponseStatusException.class, () -> add(owner, pet, "X", today, today.minusDays(1)));
    }

    @Test
    void otherUsersCannotReachThem() {
        Long priya = newUser("priya@test.example");
        Long rahul = newUser("rahul@test.example");
        Long pet = newPet(priya);
        Long rahulsPet = newPet(rahul);
        Long id = add(priya, pet, "Amoxicillin", today, null).id();

        assertEquals(0, service.findToday(rahul).size());
        assertThrows(NotFoundException.class, () -> service.findForPet(rahul, pet));
        assertThrows(NotFoundException.class, () -> service.delete(rahul, pet, id));
        assertThrows(NotFoundException.class, () -> service.delete(rahul, rahulsPet, id));
        assertThrows(NotFoundException.class, () -> add(rahul, pet, "X", today, null));
    }

    private static List<String> names(List<MedicineResponse> list) {
        return list.stream().map(MedicineResponse::medicineName).toList();
    }

    private MedicineResponse add(Long owner, Long pet, String name, LocalDate start, LocalDate end) {
        return service.create(owner, pet, new MedicineRequest(name, "1 tablet", 2, start, end, null));
    }

    private Long newUser(String email) {
        return users.saveAndFlush(new AppUser("Test", email, "not-a-real-hash")).getId();
    }

    private Long newPet(Long owner) {
        return pets.create(owner, new PetRequest("Bruno", Species.DOG, null, Gender.MALE, null, null, null)).id();
    }
}
