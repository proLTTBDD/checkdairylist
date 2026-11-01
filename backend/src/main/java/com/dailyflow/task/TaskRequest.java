package com.dailyflow.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record TaskRequest(
        @NotBlank(message = "Tieu de khong duoc de trong")
        @Size(max = 200, message = "Tieu de toi da 200 ky tu")
        String title,
        String description,
        @NotNull(message = "Ngay thuc hien khong duoc de trong")
        LocalDate taskDate,
        LocalTime taskTime,
        Priority priority,
        TaskStatus status,
        Long categoryId) {
}
