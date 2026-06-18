package com.instagram.backend.service;

import com.instagram.backend.dto.*;
import com.instagram.backend.exception.BadRequestException;
import com.instagram.backend.model.User;
import com.instagram.backend.repository.UserRepository;
import com.instagram.backend.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }
        User user = new User();
        user.setFullName(request.getFullName());
        user.setUsername(request.getUsername().toLowerCase());
        user.setEmail(request.getEmail().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("USER");
        User saved = userRepository.save(user);
        String token = jwtUtil.generateToken(saved.getUsername());
        return new AuthResponse(token, saved.getId(), saved.getUsername(),
                saved.getEmail(), saved.getFullName(), saved.getProfilePictureUrl(), saved.isPrivate());
    }

    public AuthResponse login(LoginRequest request) {
        // Find user by username or email
        User user = userRepository.findByUsername(request.getUsernameOrEmail().toLowerCase())
                .or(() -> userRepository.findByEmail(request.getUsernameOrEmail().toLowerCase()))
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(user.getUsername(), request.getPassword())
            );
        } catch (AuthenticationException e) {
            throw new BadRequestException("Invalid credentials");
        }
        String token = jwtUtil.generateToken(user.getUsername());
        return new AuthResponse(token, user.getId(), user.getUsername(),
                user.getEmail(), user.getFullName(), user.getProfilePictureUrl(), user.isPrivate());
    }
}
