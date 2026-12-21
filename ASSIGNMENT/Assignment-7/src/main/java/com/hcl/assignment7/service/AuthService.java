package com.hcl.assignment7.service;

import com.hcl.assignment7.dto.LoginRequest;
import com.hcl.assignment7.dto.LoginResponse;
import com.hcl.assignment7.entity.User;
import com.hcl.assignment7.repository.UserRepository;
import com.hcl.assignment7.security.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public AuthService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            JwtUtil jwtUtil
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username().trim(), request.password())
        );

        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        String role = user.getRole().name();
        String token = jwtUtil.generateToken(username, role);
        Instant expiresAt = jwtUtil.extractExpiration(token);

        return new LoginResponse(
                token,
                "Bearer",
                jwtUtil.getExpirationMs(),
                expiresAt,
                username,
                role
        );
    }
}
