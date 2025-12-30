package com.banco.prestamos.application.service;

import com.banco.prestamos.application.dto.AuthResponse;
import com.banco.prestamos.application.dto.LoginRequest;
import com.banco.prestamos.application.dto.RegisterRequest;
import com.banco.prestamos.domain.exception.ResourceNotFoundException;
import com.banco.prestamos.domain.exception.UserAlreadyExistsException;
import com.banco.prestamos.domain.model.User;
import com.banco.prestamos.domain.port.out.UserRepositoryPort;
import com.banco.prestamos.infrastructure.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepositoryPort userRepositoryPort;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        validateUserDoesNotExist(request);
        User user = createUser(request);
        User savedUser = userRepositoryPort.save(user);
        return buildAuthResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        authenticateUser(request);
        User user = findUserByUsername(request.getUsername());
        return buildAuthResponse(user);
    }

    private void validateUserDoesNotExist(RegisterRequest request) {
        if (userRepositoryPort.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("El nombre de usuario ya existe");
        }
        if (userRepositoryPort.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("El email ya está registrado");
        }
    }

    private User createUser(RegisterRequest request) {
        User.Role userRole = determineUserRole(request.getUsername());
        return User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .fullName(request.getFullName())
                .role(userRole)
                .build();
    }

    private User.Role determineUserRole(String username) {
        return username.toLowerCase().contains("admin")
                ? User.Role.ADMINISTRADOR
                : User.Role.CLIENTE;
    }

    private void authenticateUser(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
    }

    private User findUserByUsername(String username) {
        return userRepositoryPort.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    private AuthResponse buildAuthResponse(User user) {
        UserDetails userDetails = buildUserDetails(user);
        String jwtToken = jwtService.generateToken(userDetails, user.getRole().name());

        return AuthResponse.builder()
                .token(jwtToken)
                .username(user.getUsername())
                .role(user.getRole().name())
                .fullName(user.getFullName())
                .build();
    }

    private UserDetails buildUserDetails(User user) {
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(Collections.singletonList(
                        new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
                ))
                .build();
    }
}

