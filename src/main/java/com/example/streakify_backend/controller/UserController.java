package com.example.streakify_backend.controller;

import com.example.streakify_backend.dto.HabitDTO;
import com.example.streakify_backend.entity.Habit;
import com.example.streakify_backend.entity.HabitLog;
import com.example.streakify_backend.entity.User;
import com.example.streakify_backend.service.HabitService;
import com.example.streakify_backend.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;
    private final HabitService habitService;

    public UserController(UserService userService, HabitService habitService){
        this.userService = userService;
        this.habitService=habitService;
    }
    @PostMapping
    public User createUser(@RequestBody User user){
        return userService.createUser(user);
    }

    @GetMapping
    public List<User> getAllUsers(){
        return userService.getAllUsers();
    }
    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id){
        return userService.getUserById(id);
    }
    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id){
        userService.deleteUser(id);
    }

    @GetMapping("/{id}/dashboard")
    public Map<String, Object> getDashboard(@PathVariable Long id){

        List<Habit> habits = habitService.getHabitsByUserId(id);

        long completedToday = habits.stream()
                .filter(h -> LocalDate.now().equals(h.getLastCompletedDate()))
                .count();

        return Map.of(
                "totalHabits", habits.size(),
                "completedToday", completedToday,
                "longestStreak", habits.stream()
                        .mapToInt(Habit::getLongestStreak)
                        .max().orElse(0)
        );
    }
    @GetMapping("/{id}/habits")
    public List<Habit> getUserHabits(@PathVariable Long id) {
        return habitService.getHabitsByUserId(id);
    }
    @PostMapping("/{id}/habits")
    public Habit createHabitForUser(
            @PathVariable Long id,
            @RequestBody HabitDTO dto) {

        User user = userService.getUserById(id);
        if (user == null) {
            throw new RuntimeException("User not found");
        }

        Habit habit = new Habit();
        habit.setTitle(dto.title);
        habit.setDescription(dto.description);
        habit.setTargetDaysPerWeek(
                dto.targetDaysPerWeek
        );
        habit.setUser(user);

        return habitService.createHabit(habit);
    }

}
