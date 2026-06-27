package com.bookswap.service;

import com.bookswap.dto.auth.AuthResponse;
import com.bookswap.dto.auth.LoginRequest;
import com.bookswap.dto.auth.RegisterRequest;
import com.bookswap.entity.User;
import com.bookswap.exception.ResourceNotFoundException;
import com.bookswap.mapper.BookListingMapper;
import com.bookswap.repository.UserRepository;
import com.bookswap.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.Arrays;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final BookListingMapper mapper;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already in use: " + request.getEmail());
        }

        String initials = computeInitials(request.getName());

        User user = User.builder()
            .name(request.getName())
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .university(request.getUniversity())
            .initials(initials)
            .rating(0.0)
            .totalSales(0)
            .memberSince(String.valueOf(Year.now().getValue()))
            .build();

        user = userRepository.save(user);
        String token = jwtUtil.generateToken(user.getEmail());

        return AuthResponse.builder()
            .token(token)
            .user(mapper.toSellerResponse(user))
            .build();
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + request.getEmail()));

        String token = jwtUtil.generateToken(user.getEmail());

        return AuthResponse.builder()
            .token(token)
            .user(mapper.toSellerResponse(user))
            .build();
    }

    private String computeInitials(String name) {
        if (name == null || name.isBlank()) return "?";
        String[] parts = name.trim().split("\\s+");
        return Arrays.stream(parts)
            .filter(p -> !p.isEmpty())
            .limit(2)
            .map(p -> String.valueOf(p.charAt(0)).toUpperCase())
            .collect(Collectors.joining());
    }
}

