package com.paw360.auth;

import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface EmailTokenRepository extends JpaRepository<EmailToken, Long> {

    Optional<EmailToken> findByTokenHashAndPurpose(String tokenHash, TokenPurpose purpose);

    boolean existsByUserIdAndPurposeAndCreatedAtAfter(Long userId, TokenPurpose purpose, Instant time);

    /** Returns how many rows were deleted. If two requests use one link together, only one gets 1. */
    @Transactional
    @Modifying
    @Query("delete from EmailToken t where t.tokenHash = :hash")
    int deleteByHash(@Param("hash") String hash);

    @Transactional
    @Modifying
    @Query("delete from EmailToken t where t.userId = :userId and t.purpose = :purpose")
    void deleteOld(@Param("userId") Long userId, @Param("purpose") TokenPurpose purpose);
}
