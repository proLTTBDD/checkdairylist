package com.dailyflow.task;

import com.dailyflow.category.Category;
import com.dailyflow.category.CategoryRepository;
import com.dailyflow.exception.AccessDeniedException;
import com.dailyflow.exception.ResourceNotFoundException;
import com.dailyflow.user.User;
import com.dailyflow.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskService taskService;

    private static User userWithId(Long id) throws Exception {
        User u = new User();
        Field f = User.class.getDeclaredField("id");
        f.setAccessible(true);
        f.set(u, id);
        return u;
    }

    private static Task taskWithOwner(Long taskId, Long ownerId) throws Exception {
        Task t = new Task();
        Field f = Task.class.getDeclaredField("id");
        f.setAccessible(true);
        f.set(t, taskId);
        t.setUser(userWithId(ownerId));
        t.setTitle("Test task");
        t.setTaskDate(LocalDate.of(2026, 11, 28));
        t.setPriority(Priority.HIGH);
        t.setStatus(TaskStatus.IN_PROGRESS);
        return t;
    }

    @Test
    void createAppliesDefaultPriorityAndStatusWhenNull() throws Exception {
        when(userRepository.getReferenceById(1L)).thenReturn(userWithId(1L));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        TaskRequest req = new TaskRequest("  Hoc Spring  ", "Mo ta", LocalDate.of(2026, 11, 28),
                LocalTime.of(9, 0), null, null, null);
        TaskResponse res = taskService.create(1L, req);

        assertEquals("Hoc Spring", res.title());
        assertEquals(Priority.MEDIUM, res.priority());
        assertEquals(TaskStatus.TODO, res.status());
    }

    @Test
    void updatePreservesExistingPriorityAndStatusWhenNull() throws Exception {
        Task existing = taskWithOwner(10L, 1L);
        when(taskRepository.findWithDetailsById(10L)).thenReturn(Optional.of(existing));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        TaskRequest req = new TaskRequest("Updated title", null, LocalDate.of(2026, 11, 29),
                null, null, null, null);
        TaskResponse res = taskService.update(1L, 10L, req);

        assertEquals("Updated title", res.title());
        assertEquals(Priority.HIGH, res.priority());
        assertEquals(TaskStatus.IN_PROGRESS, res.status());
    }

    @Test
    void getThrowsAccessDeniedWhenTaskBelongsToAnotherUser() throws Exception {
        Task existing = taskWithOwner(10L, 2L);
        when(taskRepository.findWithDetailsById(10L)).thenReturn(Optional.of(existing));

        assertThrows(AccessDeniedException.class, () -> taskService.get(1L, 10L));
    }

    @Test
    void getThrowsNotFoundWhenTaskDoesNotExist() {
        when(taskRepository.findWithDetailsById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.get(1L, 999L));
    }

    @Test
    void createThrowsAccessDeniedWhenCategoryBelongsToAnotherUser() throws Exception {
        when(userRepository.getReferenceById(1L)).thenReturn(userWithId(1L));
        Category cat = new Category();
        cat.setUser(userWithId(2L));
        when(categoryRepository.findById(5L)).thenReturn(Optional.of(cat));

        TaskRequest req = new TaskRequest("Task", null, LocalDate.of(2026, 11, 28), null, null, null, 5L);
        assertThrows(AccessDeniedException.class, () -> taskService.create(1L, req));
    }
}
