package com.dailyflow.task;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @EntityGraph(attributePaths = {"category", "user"})
    Optional<Task> findWithDetailsById(Long id);

    Optional<Task> findByIdAndUserId(Long id, Long userId);

    /** Loc tuy chon theo ngay / trang thai / uu tien; luon gioi han theo user. */
    @Query("""
            select t from Task t left join fetch t.category
            where t.user.id = :userId
              and (:date is null or t.taskDate = :date)
              and (:status is null or t.status = :status)
              and (:priority is null or t.priority = :priority)
            order by t.taskDate desc, t.id desc
            """)
    List<Task> search(@Param("userId") Long userId,
                      @Param("date") LocalDate date,
                      @Param("status") TaskStatus status,
                      @Param("priority") Priority priority);

    long countByUserIdAndTaskDate(Long userId, LocalDate date);

    long countByUserIdAndTaskDateAndStatus(Long userId, LocalDate date, TaskStatus status);
}
