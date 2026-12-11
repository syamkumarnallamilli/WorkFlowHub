package com.workflowhub.backend.verification.repository;

import com.workflowhub.backend.verification.entity.VerificationToken;
import com.workflowhub.backend.verification.entity.VerificationTokenType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface VerificationTokenRepository
        extends JpaRepository<VerificationToken, Long> {

    List<VerificationToken> findAllByUserIdAndType(
            Long userId,
            VerificationTokenType type
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<VerificationToken> findByUserIdAndTypeAndUsedAtIsNull(
            Long userId,
            VerificationTokenType type
    );
}