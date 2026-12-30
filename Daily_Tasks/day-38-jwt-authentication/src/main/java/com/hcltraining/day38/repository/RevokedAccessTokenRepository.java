package com.hcltraining.day38.repository;

import com.hcltraining.day38.model.RevokedAccessToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RevokedAccessTokenRepository extends JpaRepository<RevokedAccessToken, String> {}
