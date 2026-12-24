package com.paw360.vaccination;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VaccinationRepository extends JpaRepository<Vaccination, Long> {

    /** Doses that are due come first, then the history with the newest at the top. */
    @Query("""
            select v from Vaccination v
            where v.petId = :petId
            order by v.nextDueOn asc nulls last, v.givenOn desc, v.id desc
            """)
    List<Vaccination> findForPet(@Param("petId") Long petId);

    Optional<Vaccination> findByIdAndPetId(Long id, Long petId);

    /** Everything overdue or due by the given date, for all pets of one owner. */
    @Query("""
            select v from Vaccination v
            join Pet p on p.id = v.petId
            where p.ownerId = :ownerId and v.nextDueOn <= :until
            order by v.nextDueOn, v.id
            """)
    List<Vaccination> findDue(@Param("ownerId") Long ownerId, @Param("until") LocalDate until);
}
