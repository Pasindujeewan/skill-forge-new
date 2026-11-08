package com.skillforge.authservice.service;

import com.skillforge.authservice.dto.AuthResponse;
import com.skillforge.authservice.dto.LoginRequest;
import com.skillforge.authservice.dto.RegisterRequest;
import com.skillforge.authservice.dto.TokenValidationRequest;
import com.skillforge.authservice.dto.TokenValidationResponse;

import com.skillforge.authservice.entity.AuthAccount;

import com.skillforge.authservice.repository.AuthAccountRepository;

import com.skillforge.authservice.security.JwtService;

import org.springframework.http.HttpStatus;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class AuthService {

    private final AuthAccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            AuthAccountRepository accountRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(
            RegisterRequest request
    ) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        String username = request.username()
                .trim();

        if (accountRepository.existsByEmail(email)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        if (accountRepository.existsByUsername(username)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        String passwordHash =
                passwordEncoder.encode(
                        request.password()
                );

        AuthAccount account = new AuthAccount(
                email,
                username,
                passwordHash
        );

        AuthAccount savedAccount =
                accountRepository.save(account);

        String accessToken =
                jwtService.generateAccessToken(
                        savedAccount
                );

        return new AuthResponse(
                accessToken,
                "Bearer",
                jwtService.getExpiration()
        );
    }

    @Transactional(readOnly = true)
    public AuthResponse login(
            LoginRequest request
    ) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        AuthAccount account = accountRepository
                .findByEmail(email)

                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Invalid email or password"
                        )
                );

        boolean passwordMatches =
                passwordEncoder.matches(
                        request.password(),
                        account.getPasswordHash()
                );

        if (!passwordMatches) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        String accessToken =
                jwtService.generateAccessToken(
                        account
                );

        return new AuthResponse(
                accessToken,
                "Bearer",
                jwtService.getExpiration()
        );
    }

    public TokenValidationResponse validateToken(
            TokenValidationRequest request
    ) {

        return jwtService.validateToken(
                request.token()
        );
    }
}
