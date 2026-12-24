package com.paw360.pet;

import com.paw360.common.NotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The logic for pets. Every method needs the owner, so users only reach their own pets. */
@Service
@Transactional(readOnly = true)
public class PetService {

    private final PetRepository pets;

    public PetService(PetRepository pets) {
        this.pets = pets;
    }

    public List<PetResponse> findAll(Long ownerId) {
        return pets.findAllByOwnerIdOrderByNameAsc(ownerId).stream().map(PetResponse::from).toList();
    }

    public PetResponse findOne(Long ownerId, Long id) {
        return PetResponse.from(getPet(ownerId, id));
    }

    @Transactional
    public PetResponse create(Long ownerId, PetRequest request) {
        Pet pet = new Pet(ownerId);
        copy(request, pet);
        return PetResponse.from(pets.save(pet));
    }

    @Transactional
    public PetResponse update(Long ownerId, Long id, PetRequest request) {
        Pet pet = getPet(ownerId, id);
        copy(request, pet);
        return PetResponse.from(pet);
    }

    @Transactional
    public void delete(Long ownerId, Long id) {
        pets.delete(getPet(ownerId, id));
    }

    /** Other modules call this before touching anything that belongs to a pet. */
    public void checkOwner(Long ownerId, Long petId) {
        getPet(ownerId, petId);
    }

    private Pet getPet(Long ownerId, Long id) {
        return pets.findByIdAndOwnerId(id, ownerId).orElseThrow(() -> new NotFoundException("Pet not found"));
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
