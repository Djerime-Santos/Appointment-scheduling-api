package com.Agendamento.Agendamento.Consultas.controllers;

import com.Agendamento.Agendamento.Consultas.dtos.appointments.AppointmentRequest;
import com.Agendamento.Agendamento.Consultas.dtos.appointments.AppointmentResponse;
import com.Agendamento.Agendamento.Consultas.dtos.appointments.AppointmentStatusRequest;
import com.Agendamento.Agendamento.Consultas.enums.AppointmentStatus;
import com.Agendamento.Agendamento.Consultas.enums.Role;
import com.Agendamento.Agendamento.Consultas.services.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<AppointmentResponse> create (
            @AuthenticationPrincipal Long clientId,
            @Valid @RequestBody AppointmentRequest req) {
        AppointmentResponse appointment = appointmentService.create(clientId, req);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(appointment);
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('CLIENT', 'PROVIDER')")
    public ResponseEntity<Page<AppointmentResponse>> get (
            @AuthenticationPrincipal Long userId,
            Authentication authentication,
            AppointmentStatus status,
            Pageable pageable){

        Role role = extractRole(authentication);
        Page<AppointmentResponse> appointment = appointmentService.listMine(userId, role, status, pageable);

        return ResponseEntity.ok(appointment);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('CLIENT', 'PROVIDER')")
    public ResponseEntity<AppointmentResponse> update (
            @PathVariable("id") Long id,
            @AuthenticationPrincipal Long actorId,
            Authentication authentication,
            @Valid @RequestBody AppointmentStatusRequest req) {

        Role role = extractRole(authentication);

        AppointmentResponse appointment = appointmentService.changeStatus(id, actorId, role, req.status());
        return ResponseEntity.ok(appointment);
    }

    private Role extractRole(Authentication authentication) {
        if (authentication == null) {
            throw new IllegalStateException("Utilizador não autenticado.");
        }

        return authentication.getAuthorities().stream()
                .map(auth -> auth.getAuthority().replace("ROLE_", ""))
                .map(Role::valueOf)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Role não encontrada nas autoridades."));
    }
}

























