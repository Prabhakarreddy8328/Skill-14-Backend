package com.skill14.auth.service;

import org.springframework.stereotype.Service;

import com.skill14.auth.exception.UnauthorizedException;
import com.skill14.auth.model.AppUser;
import com.skill14.auth.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@Service
public class SessionService {
  private final UserRepository userRepository;

  public SessionService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  public AppUser requireLoggedInUser(HttpSession session) {
    Object userId = session.getAttribute("loggedInUserId");
    if (userId == null) {
      throw new UnauthorizedException("Please log in first.");
    }

    return userRepository.findByUserId(String.valueOf(userId))
      .orElseThrow(() -> new UnauthorizedException("Session user not found."));
  }
}
