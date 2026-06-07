package com.bai2.repository;

import com.bai2.entity.TokenSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TokenSessionRepository extends JpaRepository<TokenSession, Long> {
    Optional<TokenSession> findByTokenValue(String tokenValue);

    List<TokenSession> findAllByAccount_Id(Long accountId);
}