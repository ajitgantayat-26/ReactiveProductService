package com.example.ReactiveProductService.controller;

import com.example.ReactiveProductService.DTO.AuthRequest;
import com.example.ReactiveProductService.DTO.AuthResponse;
import com.example.ReactiveProductService.entity.User;
import com.example.ReactiveProductService.service.AuthService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin("http://localhost:5173/")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public Mono<AuthResponse> login(@RequestBody AuthRequest authRequest) {
        return authService.authenticate(authRequest);
    }

    @PostMapping("/signup")
    public Mono<User> register(@RequestBody User user ){
        return authService.registerUser(user);
    }

    @GetMapping("/user/detail/{username}")
    public Mono<User> getUserByUsername(@PathVariable("username") String username){
        return authService.getUserbyUsername(username);
    }
}
