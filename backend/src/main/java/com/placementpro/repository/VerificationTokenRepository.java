package com.placementpro.repository;

import com.placementpro.entity.VerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface VerificationTokenRepository
        extends JpaRepository<VerificationToken, Long> {

    Optional<VerificationToken>
    findFirstByEmailAndPurposeAndUsedFalseOrderByIdDesc(
            String email, String purpose);

    void deleteByExpiryTimeBefore(LocalDateTime expiryTime);

    void deleteByEmailAndPurpose(
            String email, String purpose);
}