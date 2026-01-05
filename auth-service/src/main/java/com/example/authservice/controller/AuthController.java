package com.example.authservice.controller;

import com.example.authservice.dto.signInDto;
import com.example.authservice.dto.signUpDto;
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
    public ResponseEntity<?> register(@Valid @RequestBody signUpDto dto) {
        return authService.register(dto);
    }

    @PostMapping("/signin")
    public  ResponseEntity<?> login(@Valid @RequestBody signInDto dto) {
        return authService.login(dto);
    }
}
