package com.dailyflow.task;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record TaskResponse(Long id, String title, String description, LocalDate taskDate, LocalTime taskTime,
                           Priority priority, TaskStatus status, Long categoryId,
                           String categoryName, LocalDateTime createdAt) {

    public static TaskResponse from(Task t) {
        return new TaskResponse(t.getId(), t.getTitle(), t.getDescription(), t.getTaskDate(), t.getTaskTime(),
                t.getPriority(), t.getStatus(),
                t.getCategory() != null ? t.getCategory().getId() : null,
                t.getCategory() != null ? t.getCategory().getName() : null,
                t.getCreatedAt());
    }
}
