package com.Agendamento.Agendamento.Consultas.controllers;

import com.Agendamento.Agendamento.Consultas.dtos.auth.AuthResponse;
import com.Agendamento.Agendamento.Consultas.dtos.auth.LoginRequest;
import com.Agendamento.Agendamento.Consultas.dtos.auth.RegisterRequest;
import com.Agendamento.Agendamento.Consultas.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register (@Valid @RequestBody RegisterRequest req) {
        AuthResponse user = authService.register(req);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(user);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login (@Valid @RequestBody LoginRequest req) {
        AuthResponse user = authService.login(req);
        return ResponseEntity.ok(user);
    }
}
