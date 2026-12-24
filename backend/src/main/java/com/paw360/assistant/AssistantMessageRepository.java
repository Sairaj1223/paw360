package com.paw360.assistant;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface AssistantMessageRepository extends JpaRepository<AssistantMessage, Long> {

    /** The newest messages, newest first. */
    List<AssistantMessage> findTop50ByPetIdOrderByIdDesc(Long petId);

    @Transactional
    @Modifying
    @Query("delete from AssistantMessage m where m.petId = :petId")
    void deleteForPet(@Param("petId") Long petId);

    /**
     * Counts one question. Returns 0 if the user has none left today. It is a single SQL statement,
     * so many questions sent at the same moment still cannot pass the limit.
     */
    @Transactional
    @Modifying
    @Query(nativeQuery = true, value = """
            INSERT INTO assistant_usage AS u (user_id, day, questions) VALUES (:userId, :day, 1)
            ON CONFLICT (user_id, day) DO UPDATE SET questions = u.questions + 1
            WHERE u.questions < :limit
            """)
    int useQuestion(@Param("userId") Long userId, @Param("day") LocalDate day, @Param("limit") int limit);

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value = """
            UPDATE assistant_usage SET questions = questions - 1
            WHERE user_id = :userId AND day = :day AND questions > 0
            """)
    void giveBackQuestion(@Param("userId") Long userId, @Param("day") LocalDate day);

    @Query(nativeQuery = true, value = """
            SELECT COALESCE(SUM(questions), 0) FROM assistant_usage WHERE user_id = :userId AND day = :day
            """)
    int countQuestions(@Param("userId") Long userId, @Param("day") LocalDate day);
}
