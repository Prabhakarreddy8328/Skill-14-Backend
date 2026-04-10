package com.skill14.auth.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skill14.auth.dto.ApiResponse;
import com.skill14.auth.exception.ResourceNotFoundException;
import com.skill14.auth.exception.UnauthorizedException;
import com.skill14.auth.model.AppUser;
import com.skill14.auth.repository.UserRepository;
import com.skill14.auth.service.SessionService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/users")
public class UserController {
  private final UserRepository userRepository;
  private final SessionService sessionService;

  public UserController(UserRepository userRepository, SessionService sessionService) {
    this.userRepository = userRepository;
    this.sessionService = sessionService;
  }

  @GetMapping("/profile/{userId}")
  public ApiResponse<Map<String, Object>> getProfile(@PathVariable String userId, HttpSession session) {
    AppUser loggedInUser = sessionService.requireLoggedInUser(session);

    if (!loggedInUser.getUserId().equals(userId.trim())) {
      throw new UnauthorizedException("You can only load the logged in user's profile.");
    }

    AppUser user = userRepository.findByUserId(userId.trim())
      .orElseThrow(() -> new ResourceNotFoundException("User not found."));

    return new ApiResponse<>(true, "Profile loaded successfully.", toUserMap(user));
  }

  private Map<String, Object> toUserMap(AppUser user) {
    Map<String, Object> map = new LinkedHashMap<>();
    map.put("id", user.getId());
    map.put("fullName", user.getFullName());
    map.put("username", user.getUsername());
    map.put("email", user.getEmail());
    map.put("userId", user.getUserId());
    return map;
  }
}
