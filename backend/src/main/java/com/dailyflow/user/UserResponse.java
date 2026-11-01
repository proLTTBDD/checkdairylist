package com.dailyflow.user;

import java.time.LocalDateTime;

/** Thong tin user tra ve cho client (khong bao gio co password). */
public record UserResponse(Long id, String username, String email, String fullName, LocalDateTime createdAt) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getUsername(), u.getEmail(), u.getFullName(), u.getCreatedAt());
    }
}
