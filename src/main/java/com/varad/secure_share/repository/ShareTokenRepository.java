package com.varad.secure_share.repository;

import com.varad.secure_share.entity.ShareToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShareTokenRepository
        extends JpaRepository<ShareToken, Long> {

    Optional<ShareToken> findByToken(String token);
}