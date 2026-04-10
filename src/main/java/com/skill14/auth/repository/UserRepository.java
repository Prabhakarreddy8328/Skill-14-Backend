package com.skill14.auth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.skill14.auth.model.AppUser;

public interface UserRepository extends JpaRepository<AppUser, Long> {
  Optional<AppUser> findByUserId(String userId);
  Optional<AppUser> findByUsername(String username);
  Optional<AppUser> findByEmail(String email);
}
