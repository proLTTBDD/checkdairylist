package com.dailyflow.task;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<TaskResponse> list(@AuthenticationPrincipal Long userId,
                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                   @RequestParam(required = false) TaskStatus status,
                                   @RequestParam(required = false) Priority priority) {
        return taskService.list(userId, date, status, priority);
    }

    @GetMapping("/{id}")
    public TaskResponse get(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        return taskService.get(userId, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(@AuthenticationPrincipal Long userId, @Valid @RequestBody TaskRequest req) {
        return taskService.create(userId, req);
    }

    @PutMapping("/{id}")
    public TaskResponse update(@AuthenticationPrincipal Long userId, @PathVariable Long id,
                               @Valid @RequestBody TaskRequest req) {
        return taskService.update(userId, id, req);
    }

    @PatchMapping("/{id}/status")
    public TaskResponse updateStatus(@AuthenticationPrincipal Long userId, @PathVariable Long id,
                                     @Valid @RequestBody StatusRequest req) {
        return taskService.updateStatus(userId, id, req.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        taskService.delete(userId, id);
    }
}
