package com.Agendamento.Agendamento.Consultas.services;

import com.Agendamento.Agendamento.Consultas.dtos.auth.AuthResponse;
import com.Agendamento.Agendamento.Consultas.dtos.auth.LoginRequest;
import com.Agendamento.Agendamento.Consultas.dtos.auth.RegisterRequest;
import com.Agendamento.Agendamento.Consultas.enums.Role;
import com.Agendamento.Agendamento.Consultas.exceptions.*;
import com.Agendamento.Agendamento.Consultas.models.User;
import com.Agendamento.Agendamento.Consultas.repositories.UserRepository;
import com.Agendamento.Agendamento.Consultas.security.JwtService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {

        Role requestedRole = req.role() != null ? req.role() : Role.CLIENT;
        if (req.role() == null) {
            throw new BadRequestException("O role é obrigatorio.");
        }
        if (req.role() == Role.ADMIN) {
            throw new BadRequestException("Não é permitido registar utilizadores com perfil ADMIN.");
        }
        String normalizedEmail = req.email().trim().toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ConflictException("Já existe uma conta registada com este email.");
        }

        User user = new User();
        user.setName(req.name().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setRole(requestedRole);
        user.setActive(true);

        try {
            User saved = userRepository.save(user);
            String token = jwtService.generateToken(saved);
            return AuthResponse.from(saved, token);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Email already registered.");
        }
    }


    @Transactional(readOnly = true)
    public AuthResponse login (LoginRequest req) {
        String normalizedEmail = req.email().trim().toLowerCase();

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid credentials."));

        if (!user.isActive()) {
            throw new ForbiddenException("A conta está desativada.");
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(normalizedEmail, req.password()));

        } catch (DisabledException e) {
            throw new ForbiddenException("A conta está desativada.");
        } catch (AuthenticationException e) {
            throw new InvalidCredentialsException("Credenciais inválidas.");
        }
        
        String token = jwtService.generateToken(user);
        return AuthResponse.from(user, token);

    }
}
