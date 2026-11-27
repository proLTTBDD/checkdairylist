package com.dailyflow.task;

import com.dailyflow.category.Category;
import com.dailyflow.category.CategoryRepository;
import com.dailyflow.exception.AccessDeniedException;
import com.dailyflow.exception.ResourceNotFoundException;
import com.dailyflow.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** Moi thao tac deu gan voi userId lay tu JWT -> nguoi dung khong the dung vao task cua nguoi khac. */
@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, CategoryRepository categoryRepository,
                       UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> list(Long userId, LocalDate date, TaskStatus status, Priority priority) {
        return taskRepository.search(userId, date, status, priority).stream().map(TaskResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse get(Long userId, Long id) {
        return TaskResponse.from(find(userId, id));
    }

    @Transactional
    public TaskResponse create(Long userId, TaskRequest req) {
        Task task = new Task();
        task.setUser(userRepository.getReferenceById(userId));
        apply(task, userId, req, true);
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse update(Long userId, Long id, TaskRequest req) {
        Task task = find(userId, id);
        apply(task, userId, req, false);
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateStatus(Long userId, Long id, TaskStatus status) {
        Task task = find(userId, id);
        task.setStatus(status);
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public void delete(Long userId, Long id) {
        taskRepository.delete(find(userId, id));
    }

    private Task find(Long userId, Long id) {
        Task task = taskRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay cong viec"));
        if (!task.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("Ban khong co quyen truy cap cong viec nay");
        }
        return task;
    }

    private void apply(Task task, Long userId, TaskRequest req, boolean isCreate) {
        task.setTitle(req.title().trim());
        task.setDescription(req.description());
        task.setTaskDate(req.taskDate());
        task.setTaskTime(req.taskTime());
        if (req.priority() != null) {
            task.setPriority(req.priority());
        } else if (isCreate) {
            task.setPriority(Priority.MEDIUM);
        }
        if (req.status() != null) {
            task.setStatus(req.status());
        } else if (isCreate) {
            task.setStatus(TaskStatus.TODO);
        }
        if (req.categoryId() == null) {
            task.setCategory(null);
        } else {
            Category category = categoryRepository.findById(req.categoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay danh muc"));
            if (!category.getUser().getId().equals(userId)) {
                throw new AccessDeniedException("Ban khong co quyen su dung danh muc nay");
            }
            task.setCategory(category);
        }
    }
}
