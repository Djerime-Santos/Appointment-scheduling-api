package com.Agendamento.Agendamento.Consultas.controllers;

import com.Agendamento.Agendamento.Consultas.dtos.services.ServiceRequest;
import com.Agendamento.Agendamento.Consultas.dtos.services.ServiceResponse;
import com.Agendamento.Agendamento.Consultas.services.ServiceCatalogService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Pageable;

@RestController
@RequestMapping("/services")
public class ServiceOfferingController {

    private final ServiceCatalogService serviceCatalogService;

    public ServiceOfferingController(ServiceCatalogService serviceCatalogService) {
        this.serviceCatalogService = serviceCatalogService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PROVIDER', 'ADMIN')")
    public ResponseEntity<ServiceResponse> create (@AuthenticationPrincipal Long providerId, @Valid @RequestBody ServiceRequest req) {
        ServiceResponse service = serviceCatalogService.create(providerId, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(service);
    }

    @GetMapping
    public ResponseEntity<Page<ServiceResponse>> getAll(@RequestParam(required = false) Long providerId, Pageable pageable) {
        Page<ServiceResponse> service = serviceCatalogService.listActive(providerId, pageable);
        return ResponseEntity.ok(service);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROVIDER', 'ADMIN')")
    public ResponseEntity<ServiceResponse> update (
            @PathVariable("id") Long serviceId,
            @AuthenticationPrincipal Long userId,
            Authentication authentication,
            @Valid @RequestBody ServiceRequest req) {


        boolean isAdmin = authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        ServiceResponse service = serviceCatalogService.update(serviceId, userId, isAdmin, req);
        return ResponseEntity.ok(service);
    }
}
