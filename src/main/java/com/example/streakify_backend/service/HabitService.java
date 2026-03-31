package com.example.streakify_backend.service;

import com.example.streakify_backend.entity.Habit;
import com.example.streakify_backend.repository.HabitRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HabitService {
    public final HabitRepository habitRepository;
    public HabitService(HabitRepository habitRepository){
        this.habitRepository=habitRepository;
    }

    public Habit createHabit(Habit habit){
        return habitRepository.save(habit);
    }

    public List<Habit> getAllHabits(){
        return habitRepository.findAll();
    }
    public List<Habit> getHabitsByUserId(Long userId){
        return habitRepository.findUserById(userId);
    }
}
