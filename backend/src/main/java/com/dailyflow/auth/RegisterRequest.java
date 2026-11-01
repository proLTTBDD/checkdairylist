package com.dailyflow.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Username khong duoc de trong")
        @Size(min = 3, max = 50, message = "Username tu 3 den 50 ky tu")
        @Pattern(regexp = "^[A-Za-z0-9_.]+$", message = "Username chi gom chu, so, dau _ va .")
        String username,
        @NotBlank(message = "Email khong duoc de trong")
        @Email(message = "Email khong hop le")
        @Size(max = 100, message = "Email toi da 100 ky tu")
        String email,
        @NotBlank(message = "Mat khau khong duoc de trong")
        @Size(min = 6, max = 72, message = "Mat khau tu 6 den 72 ky tu")
        String password,
        @Size(max = 100, message = "Ho ten toi da 100 ky tu")
        String fullName) {
}
