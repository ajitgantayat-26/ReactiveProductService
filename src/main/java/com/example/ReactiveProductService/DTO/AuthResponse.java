package com.example.ReactiveProductService.DTO;

import java.util.List;

public record AuthResponse(String token, String username, String firstName, List<String> roles, Long expiresAt) {
}
