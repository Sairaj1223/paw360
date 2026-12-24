package com.paw360.pet;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring writes the SQL for these methods. */
public interface PetRepository extends JpaRepository<Pet, Long> {

    List<Pet> findAllByOwnerIdOrderByNameAsc(Long ownerId);

    Optional<Pet> findByIdAndOwnerId(Long id, Long ownerId);
}
