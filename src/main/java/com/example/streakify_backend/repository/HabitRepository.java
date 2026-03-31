package com.example.streakify_backend.repository;

import com.example.streakify_backend.entity.Habit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HabitRepository extends JpaRepository<Habit, Long> {
    List<Habit> findUserById(Long userId);
}

