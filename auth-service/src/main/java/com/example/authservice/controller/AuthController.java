package com.example.authservice.controller;

import com.example.authservice.dto.SignInDto;
import com.example.authservice.dto.SignUpDto;
import com.example.authservice.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<?> register(@Valid @RequestBody SignUpDto dto) {
        return authService.register(dto);
    }

    @PostMapping("/signin")
    public  ResponseEntity<?> login(@Valid @RequestBody SignInDto dto) {
        return authService.login(dto);
    }
}
