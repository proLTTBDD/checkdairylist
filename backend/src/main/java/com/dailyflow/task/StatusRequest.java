package com.dailyflow.task;

import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull(message = "Trang thai khong duoc de trong") TaskStatus status) {
}
