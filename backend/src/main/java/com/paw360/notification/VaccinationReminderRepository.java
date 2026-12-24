package com.paw360.notification;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VaccinationReminderRepository extends JpaRepository<VaccinationReminder, Long> {

    /**
     * Vaccines due by the given date that still need a reminder. Each due date gets at most two:
     * one before it, and one after it has passed.
     */
    @Query("""
            select new com.paw360.notification.DueVaccine(
                v.id, v.vaccineName, v.nextDueOn, p.name, u.name, u.email)
            from Vaccination v
            join Pet p on p.id = v.petId
            join AppUser u on u.id = p.ownerId
            where u.emailReminders = true
              and u.emailVerified = true
              and v.nextDueOn <= :until
              and not exists (
                  select r.id from VaccinationReminder r
                  where r.vaccinationId = v.id
                    and r.dueOn = v.nextDueOn
                    and (r.overdue = true or v.nextDueOn >= :today))
            order by v.nextDueOn, p.name
            """)
    List<DueVaccine> findWaiting(@Param("today") LocalDate today, @Param("until") LocalDate until);
}
