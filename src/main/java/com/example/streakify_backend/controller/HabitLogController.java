package com.example.streakify_backend.controller;

import com.example.streakify_backend.entity.Habit;
import com.example.streakify_backend.entity.HabitLog;
import com.example.streakify_backend.repository.HabitLogRepository;
import com.example.streakify_backend.repository.HabitRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/habits/{habitId}/logs")
public class HabitLogController {

    private final HabitRepository habitRepository;
    private final HabitLogRepository habitLogRepository;

    public HabitLogController(HabitRepository habitRepository,
                              HabitLogRepository habitLogRepository) {
        this.habitRepository = habitRepository;
        this.habitLogRepository = habitLogRepository;
    }

    // ✅ GET ALL LOGS
    @GetMapping
    public List<HabitLog> getLogs(@PathVariable Long habitId){
        return habitLogRepository.findByHabitId(habitId);
    }

    // ✅ ADD LOG
    @PostMapping
    public HabitLog logHabit(@PathVariable Long habitId,
                             @RequestParam LocalDate date){

        if(date.isAfter(LocalDate.now())){
            throw new RuntimeException("Cannot log future date");
        }

        if(habitLogRepository.existsByHabitIdAndLogDate(habitId, date)){
            throw new RuntimeException("Already logged for this date");
        }

        Habit habit = habitRepository.findById(habitId).orElseThrow();

        HabitLog log = new HabitLog();
        log.setHabit(habit);
        log.setLogDate(date);
        log.setCompleted(true);

        updateStreak(habit, date);

        return habitLogRepository.save(log);
    }

    // ✅ STREAK LOGIC (FIXED)
    private void updateStreak(Habit habit, LocalDate date){

        if (habit.getLastCompletedDate() == null) {
            habit.setStreakCount(1);
        }
        else if (habit.getLastCompletedDate().plusDays(1).isEqual(date)) {
            habit.setStreakCount(habit.getStreakCount() + 1);
        }
        else if (habit.getLastCompletedDate().isEqual(date)) {
            return; // already counted
        }
        else {
            habit.setStreakCount(1);
        }

        // ✅ FIXED longest streak
        if (habit.getStreakCount() > habit.getLongestStreak()) {
            habit.setLongestStreak(habit.getStreakCount());
        }

        habit.setLastCompletedDate(date);
        habitRepository.save(habit);
    }

    // ✅ WEEKLY PROGRESS
    @GetMapping("/weekly")
    public long getWeeklyProgress(@PathVariable Long habitId){

        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(6);

        return habitLogRepository.findByHabitId(habitId).stream()
                .filter(log -> !log.getLogDate().isBefore(weekStart))
                .count();
    }

    // ✅ DELETE LOG (CORRECTED)
    @DeleteMapping("/{logId}")
    public void deleteLog(@PathVariable Long logId){
        habitLogRepository.deleteById(logId);
    }
}