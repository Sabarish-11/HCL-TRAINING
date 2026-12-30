package com.hcltraining.day38.repository;

import com.hcltraining.day38.model.RefreshSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RefreshSessionRepository extends JpaRepository<RefreshSession, Long> {
    Optional<RefreshSession> findByTokenHash(String tokenHash);
}
