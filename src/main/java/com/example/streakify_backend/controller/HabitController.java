package com.example.streakify_backend.controller;

import com.example.streakify_backend.dto.HabitDTO;
import com.example.streakify_backend.entity.Habit;
import com.example.streakify_backend.entity.User;
import com.example.streakify_backend.repository.HabitRepository;
import com.example.streakify_backend.repository.UserRepository;
import com.example.streakify_backend.service.HabitService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/habits")
public class HabitController {

    private final HabitService habitService;
    private final UserRepository userRepository;
    private final HabitRepository habitRepository;

    public HabitController(HabitService habitService, UserRepository userRepository, HabitRepository habitRepository){
        this.habitService=habitService;
        this.userRepository = userRepository;
        this.habitRepository = habitRepository;
    }

    @PostMapping
    public Habit createHabit(@Valid @RequestBody HabitDTO dto){
        User user = userRepository.findById(dto.userId).orElseThrow();
        Habit habit = new Habit();
        habit.setTitle(dto.title);
        habit.setDescription(dto.description);
        habit.setTargetDaysPerWeek(dto.targetDaysPerWeek);
        habit.setUser(user);
        return habitService.createHabit(habit);
    }

    @GetMapping
    public List<Habit> getHabits(){
        return habitService.getAllHabits();
    }

    @PutMapping("/{id}/complete")
    public Habit completeHabit(@PathVariable Long id) {
        Habit habit = habitRepository.findById(id).orElseThrow();

        LocalDate today = LocalDate.now();
        LocalDate lastDate = habit.getLastCompletedDate();

        if (lastDate == null) {
            // first time completion
            habit.setStreakCount(1);
        }
        else if (lastDate.plusDays(1).isEqual(today)) {
            // consecutive day → increase streak
            habit.setStreakCount(habit.getStreakCount() + 1);
        }
        else if (lastDate.isEqual(today)) {
            // already completed today → do nothing
            return habit;
        }
        else {
            // missed a day → reset streak
            habit.setStreakCount(1);
        }

        // update longest streak
        if (habit.getStreakCount() > habit.getLongestStreak()) {
            habit.setLongestStreak(habit.getStreakCount());
        }

        habit.setLastCompletedDate(today);
        return habitRepository.save(habit);
    }
    @GetMapping("/{id}/habits")
    public List<Habit> getUserHabits(@PathVariable Long id){
        return habitService.getHabitsByUserId(id);
    }

//    @DeleteMapping("/{id}")
//    public void deleteHabit(@PathVariable Long id){
//        Habit habit = habitRepository.findById(id)
//                        .orElseThrow(()-> new RuntimeException("Habit not found"));
//        habitRepository.delete(habit);
//    }

    @DeleteMapping("/{id}")
    public void deleteHabit(@PathVariable Long id, @RequestParam Long userId){

        Habit habit = habitRepository.findById(id).orElseThrow();

        if(!habit.getUser().getId().equals(userId)){
            throw new RuntimeException("Unauthorized");
        }

        habitRepository.delete(habit);
    }

    @GetMapping("/{id}/streak")
    public Map<String, Integer> getStreak(@PathVariable Long id){
        Habit habit = habitRepository.findById(id).orElseThrow();

        return Map.of(
                "currentStreak", habit.getStreakCount(),
                "longestStreak", habit.getLongestStreak()
        );
    }
}
