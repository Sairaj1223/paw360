package com.paw360.medicine;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    List<Medicine> findAllByPetIdOrderByStartDateDescIdDesc(Long petId);

    Optional<Medicine> findByIdAndPetId(Long id, Long petId);

    /** Medicines to give on the given day, for all pets of one owner. */
    @Query("""
            select m from Medicine m
            join Pet p on p.id = m.petId
            where p.ownerId = :ownerId
              and m.startDate <= :day
              and (m.endDate is null or m.endDate >= :day)
            order by p.name, m.medicineName, m.id
            """)
    List<Medicine> findActive(@Param("ownerId") Long ownerId, @Param("day") LocalDate day);
}
