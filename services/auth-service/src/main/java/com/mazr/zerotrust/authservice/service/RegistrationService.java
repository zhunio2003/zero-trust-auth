package com.mazr.zerotrust.authservice.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.mazr.zerotrust.authservice.exception.EmailAlreadyExistsException;
import com.mazr.zerotrust.authservice.model.dto.RegisterRequest;
import com.mazr.zerotrust.authservice.model.dto.RegisterResponse;
import com.mazr.zerotrust.authservice.model.entity.User;
import com.mazr.zerotrust.authservice.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class RegistrationService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public RegisterResponse register(RegisterRequest dto) {

    if (userRepository.existsByEmail(dto.email())) {
      throw new EmailAlreadyExistsException(dto.email());
    }   
    
    User user = User.builder()
      .email(dto.email())
      .passwordHash(passwordEncoder.encode(dto.password()))
      .role(dto.role())
      .department(dto.department())
      .enabled(true)
      .build();

    User saved = userRepository.save(user);

    return RegisterResponse.builder()
      .id(saved.getId())
      .email(saved.getEmail())
      .role(saved.getRole())
      .department(saved.getDepartment())
      .createdAt(saved.getCreatedAt())
      .build();
    
  }



}
