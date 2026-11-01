package com.dailyflow.dashboard;

import com.dailyflow.task.TaskRepository;
import com.dailyflow.task.TaskStatus;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final TaskRepository taskRepository;

    public DashboardController(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    /** Thong ke theo ngay (mac dinh hom nay). completionRate = done / total * 100, lam tron. */
    @GetMapping("/summary")
    public DashboardSummary summary(@AuthenticationPrincipal Long userId,
                                    @RequestParam(required = false)
                                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate day = date != null ? date : LocalDate.now();
        long total = taskRepository.countByUserIdAndTaskDate(userId, day);
        long todo = taskRepository.countByUserIdAndTaskDateAndStatus(userId, day, TaskStatus.TODO);
        long inProgress = taskRepository.countByUserIdAndTaskDateAndStatus(userId, day, TaskStatus.IN_PROGRESS);
        long done = taskRepository.countByUserIdAndTaskDateAndStatus(userId, day, TaskStatus.DONE);
        long rate = total == 0 ? 0 : Math.round(done * 100.0 / total);
        return new DashboardSummary(total, todo, inProgress, done, rate);
    }
}
