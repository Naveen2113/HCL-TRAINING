package com.example.booksapi.repository;

import com.example.booksapi.model.RevokedAccessToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface RevokedAccessTokenRepository extends JpaRepository<RevokedAccessToken, Long> {
    boolean existsByJti(String jti);

    @Modifying
    @Query("DELETE FROM RevokedAccessToken t WHERE t.expiresAt < :now")
    int deleteExpired(@Param("now") Instant now);
}
