package com.Agendamento.Agendamento.Consultas.controllers;

import com.Agendamento.Agendamento.Consultas.dtos.admin.RoleUpdateRequest;
import com.Agendamento.Agendamento.Consultas.dtos.admin.StatusUpdateRequest;
import com.Agendamento.Agendamento.Consultas.dtos.admin.UserResponse;
import com.Agendamento.Agendamento.Consultas.enums.Role;
import com.Agendamento.Agendamento.Consultas.services.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<Page<UserResponse>> getUsers (@RequestParam(required = false) Role role, Pageable pageable) {
        Page<UserResponse> users = userService.listUsers(role, pageable);
        return ResponseEntity.ok(users);
    }

    @PatchMapping("{id}/role")
    public ResponseEntity<UserResponse> updateRole (@PathVariable Long id, @Valid @RequestBody RoleUpdateRequest req) {
        UserResponse user = userService.updateRole(id, req.role());
        return ResponseEntity.ok(user);
    }

    @PatchMapping("{id}/status")
    public ResponseEntity<UserResponse> updateStatus (@Valid @PathVariable Long id, @Valid @RequestBody StatusUpdateRequest req) {
        UserResponse user = userService.updateStatus(id, req.active());
        return ResponseEntity.ok(user);
    }
}
