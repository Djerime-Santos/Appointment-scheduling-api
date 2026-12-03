package com.Agendamento.Agendamento.Consultas.controllers;

import com.Agendamento.Agendamento.Consultas.dtos.availability.AvailabilityRequest;
import com.Agendamento.Agendamento.Consultas.dtos.availability.AvailabilityResponse;
import com.Agendamento.Agendamento.Consultas.models.AvailabilitySlot;
import com.Agendamento.Agendamento.Consultas.services.AvailabilityService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/providers")
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    public AvailabilityController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @PostMapping("/me/availabilities")
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<AvailabilityResponse> addSlot (
            @AuthenticationPrincipal Long providerId,
            @Valid @RequestBody AvailabilityRequest req) {

        AvailabilityResponse slot = availabilityService.addSlot(providerId, req);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(slot);
    }

    @GetMapping("/{providerId}/availabilities")
    public ResponseEntity<List<AvailabilityResponse>> listAvailabilities(@PathVariable("providerId") Long providerId){
        List<AvailabilityResponse> slot = availabilityService.listByProvider(providerId);
        return ResponseEntity.ok(slot);
    }
}
