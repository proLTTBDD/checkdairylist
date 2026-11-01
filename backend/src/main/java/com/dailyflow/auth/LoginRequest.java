package com.dailyflow.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Email khong duoc de trong") String email,
        @NotBlank(message = "Mat khau khong duoc de trong") String password) {
}
