package com.dailyflow.dashboard;

import com.dailyflow.task.TaskRepository;
import com.dailyflow.task.TaskStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardControllerTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private DashboardController dashboardController;

    @Test
    void summaryCalculatesRoundedCompletionRateForGivenDate() {
        LocalDate day = LocalDate.of(2026, 12, 3);
        when(taskRepository.countByUserIdAndTaskDate(1L, day)).thenReturn(3L);
        when(taskRepository.countByUserIdAndTaskDateAndStatus(1L, day, TaskStatus.TODO)).thenReturn(0L);
        when(taskRepository.countByUserIdAndTaskDateAndStatus(1L, day, TaskStatus.IN_PROGRESS)).thenReturn(1L);
        when(taskRepository.countByUserIdAndTaskDateAndStatus(1L, day, TaskStatus.DONE)).thenReturn(2L);

        DashboardSummary res = dashboardController.summary(1L, day);

        assertEquals(3L, res.total());
        assertEquals(0L, res.todo());
        assertEquals(1L, res.inProgress());
        assertEquals(2L, res.done());
        assertEquals(67L, res.completionRate());
    }

    @Test
    void summaryReturnsZeroRateWhenNoTasksExist() {
        LocalDate day = LocalDate.of(2026, 12, 3);
        when(taskRepository.countByUserIdAndTaskDate(1L, day)).thenReturn(0L);
        when(taskRepository.countByUserIdAndTaskDateAndStatus(1L, day, TaskStatus.TODO)).thenReturn(0L);
        when(taskRepository.countByUserIdAndTaskDateAndStatus(1L, day, TaskStatus.IN_PROGRESS)).thenReturn(0L);
        when(taskRepository.countByUserIdAndTaskDateAndStatus(1L, day, TaskStatus.DONE)).thenReturn(0L);

        DashboardSummary res = dashboardController.summary(1L, day);

        assertEquals(0L, res.total());
        assertEquals(0L, res.completionRate());
    }

    @Test
    void summaryDefaultsToTodayWhenDateIsNull() {
        LocalDate today = LocalDate.now();
        when(taskRepository.countByUserIdAndTaskDate(2L, today)).thenReturn(4L);
        when(taskRepository.countByUserIdAndTaskDateAndStatus(2L, today, TaskStatus.TODO)).thenReturn(1L);
        when(taskRepository.countByUserIdAndTaskDateAndStatus(2L, today, TaskStatus.IN_PROGRESS)).thenReturn(1L);
        when(taskRepository.countByUserIdAndTaskDateAndStatus(2L, today, TaskStatus.DONE)).thenReturn(2L);

        DashboardSummary res = dashboardController.summary(2L, null);

        verify(taskRepository).countByUserIdAndTaskDate(2L, today);
        assertEquals(50L, res.completionRate());
    }
}
