package com.paw360.pet;

import com.paw360.common.NotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The logic for pets. */
@Service
@Transactional(readOnly = true)
public class PetService {

    private final PetRepository pets;

    public PetService(PetRepository pets) {
        this.pets = pets;
    }

    public List<PetResponse> findAll() {
        return pets.findAllByOrderByNameAsc().stream().map(PetResponse::from).toList();
    }

    public PetResponse findOne(Long id) {
        return PetResponse.from(getPet(id));
    }

    @Transactional
    public PetResponse create(PetRequest request) {
        Pet pet = new Pet();
        copy(request, pet);
        return PetResponse.from(pets.save(pet));
    }

    @Transactional
    public PetResponse update(Long id, PetRequest request) {
        Pet pet = getPet(id);
        copy(request, pet);
        return PetResponse.from(pet);
    }

    @Transactional
    public void delete(Long id) {
        pets.delete(getPet(id));
    }

    private Pet getPet(Long id) {
        return pets.findById(id).orElseThrow(() -> new NotFoundException("Pet not found"));
    }

    private void copy(PetRequest request, Pet pet) {
        pet.setName(request.name().trim());
        pet.setSpecies(request.species());
        pet.setBreed(request.breed());
        pet.setGender(request.gender());
        pet.setDateOfBirth(request.dateOfBirth());
        pet.setWeightKg(request.weightKg());
        pet.setNotes(request.notes());
    }
}
