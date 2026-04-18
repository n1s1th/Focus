package com.brainrot.backend.controller;

import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/leaderboard")
public class LeaderboardController {

    // Simple in-memory storage for demonstration
    private static final Map<String, Integer> userScores = new ConcurrentHashMap<>();

    @PostMapping("/sync")
    public void syncScore(@RequestParam String userId, @RequestParam int focusScore) {
        userScores.put(userId, focusScore);
    }

    @GetMapping
    public List<Map.Entry<String, Integer>> getLeaderboard() {
        List<Map.Entry<String, Integer>> sortedList = new ArrayList<>(userScores.entrySet());
        sortedList.sort((a, b) -> b.getValue().compareTo(a.getValue())); // Descending
        return sortedList;
    }
}
