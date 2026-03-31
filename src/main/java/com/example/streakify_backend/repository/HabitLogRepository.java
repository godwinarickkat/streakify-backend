package com.example.streakify_backend.repository;

import com.example.streakify_backend.entity.HabitLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface HabitLogRepository extends JpaRepository<HabitLog, Long> {
    List<HabitLog> findByHabitId(Long habitId);
    boolean existsByHabitIdAndLogDate(Long habitId, LocalDate date);
}
