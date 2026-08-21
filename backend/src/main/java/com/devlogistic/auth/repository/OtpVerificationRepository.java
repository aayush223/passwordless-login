package com.devlogistic.auth.repository;

import com.devlogistic.auth.entity.OtpVerification;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<OtpVerification> findByEmail(String email);
}
