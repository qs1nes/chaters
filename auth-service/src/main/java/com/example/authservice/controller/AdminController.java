package com.example.authservice.controller;

import com.example.authservice.service.AdminService;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Validated
public class AdminController {
    private final AdminService adminService;

    @PostMapping("/users/{id}/roles")
    public ResponseEntity<String>  getAdmin(
            @PathVariable @Min(1) Long id,
            @RequestParam String roleName
    ){
        adminService.addRoleToUser(id, roleName);
        return ResponseEntity.ok("Role " + roleName + " added to user " + id);
    }
}
