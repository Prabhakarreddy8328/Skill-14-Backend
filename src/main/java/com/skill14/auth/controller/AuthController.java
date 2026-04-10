package com.skill14.auth.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skill14.auth.dto.ApiResponse;
import com.skill14.auth.dto.AuthRequest;
import com.skill14.auth.dto.RegisterRequest;
import com.skill14.auth.exception.BadRequestException;
import com.skill14.auth.exception.UnauthorizedException;
import com.skill14.auth.model.AppUser;
import com.skill14.auth.repository.UserRepository;
import com.skill14.auth.service.SessionService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final UserRepository userRepository;
  private final SessionService sessionService;
  private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  public AuthController(UserRepository userRepository, SessionService sessionService) {
    this.userRepository = userRepository;
    this.sessionService = sessionService;
  }

  @PostMapping("/register")
  public ApiResponse<Map<String, Object>> register(@Validated @RequestBody RegisterRequest request) {
    if (userRepository.findByUserId(request.getUserId().trim()).isPresent()) {
      throw new BadRequestException("User ID already exists.");
    }
    if (userRepository.findByUsername(request.getUsername().trim()).isPresent()) {
      throw new BadRequestException("Username already exists.");
    }
    if (userRepository.findByEmail(request.getEmail().trim()).isPresent()) {
      throw new BadRequestException("Email already exists.");
    }

    AppUser user = new AppUser();
    user.setFullName(request.getFullName().trim());
    user.setUsername(request.getUsername().trim());
    user.setEmail(request.getEmail().trim());
    user.setUserId(request.getUserId().trim());
    user.setPassword(passwordEncoder.encode(request.getPassword()));
    userRepository.save(user);

    return new ApiResponse<>(true, "Registration successful.", toUserMap(user));
  }

  @PostMapping("/login")
  public ApiResponse<Map<String, Object>> login(@Validated @RequestBody AuthRequest request, HttpSession session) {
    AppUser user = userRepository.findByUserId(request.getUserId().trim())
      .orElseThrow(() -> new UnauthorizedException("Invalid user ID or password."));

    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
      throw new UnauthorizedException("Invalid user ID or password.");
    }

    session.setAttribute("loggedInUserId", user.getUserId());
    return new ApiResponse<>(true, "Login successful.", toUserMap(user));
  }

  @GetMapping("/me")
  public ApiResponse<Map<String, Object>> getCurrentUser(HttpSession session) {
    AppUser user = sessionService.requireLoggedInUser(session);
    return new ApiResponse<>(true, "Current session loaded.", toUserMap(user));
  }

  @PostMapping("/logout")
  public ApiResponse<Object> logout(HttpSession session) {
    session.invalidate();
    return new ApiResponse<>(true, "Logout successful.", null);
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
