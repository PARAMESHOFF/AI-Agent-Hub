
package com.parameshwar.aiAgentHub.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.parameshwar.aiAgentHub.entity.AppUser;

public interface UserRepository extends JpaRepository<AppUser, Long> {

    boolean existsByEmail(String email);

    Optional<AppUser> findByEmail(String email);
}

