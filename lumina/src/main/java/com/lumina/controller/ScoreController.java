package com.lumina.controller;

import com.lumina.model.Score;
import com.lumina.service.ScoreService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/scores")
public class ScoreController {

    private final ScoreService scoreService;

    public ScoreController(ScoreService scoreService) {
        this.scoreService = scoreService;
    }

    @GetMapping
    public ResponseEntity<?> myScores(HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) return ResponseEntity.status(401).body(Map.of("error","Not logged in."));

        List<Score> scores = scoreService.getScoresForUser(username);
        List<Map<String,Object>> rows = new ArrayList<>();
        for (Score s : scores) {
            Map<String,Object> m = new LinkedHashMap<>();
            m.put("subject",     s.getSubject());
            m.put("level",       s.getLevel());
            m.put("score",       s.getScore());
            m.put("total",       s.getTotal());
            m.put("attemptedAt", s.getAttemptedAt().toString());
            rows.add(m);
        }
        Map<String,Object> resp = new LinkedHashMap<>();
        resp.put("username",  username);
        resp.put("scores",    rows);
        resp.put("total",     scoreService.getTotalScore(username));
        resp.put("average",   Math.round(scoreService.getAverageScore(username) * 10.0) / 10.0);
        resp.put("attempts",  scoreService.getAttemptCount(username));
        resp.put("streak",    scoreService.getStreak(username));
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/progress")
    public ResponseEntity<?> progress(HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) return ResponseEntity.status(401).body(Map.of("error","Not logged in."));
        Map<String,Object> resp = new LinkedHashMap<>();
        resp.put("progress", scoreService.getProgressMap(username));
        resp.put("streak",   scoreService.getStreak(username));
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<?> leaderboard(HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) return ResponseEntity.status(401).body(Map.of("error","Not logged in."));
        return ResponseEntity.ok(Map.of("leaderboard", scoreService.getLeaderboard()));
    }

    @GetMapping("/nextlevel/{subject}")
    public ResponseEntity<?> nextLevel(@PathVariable String subject, HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) return ResponseEntity.status(401).body(Map.of("error","Not logged in."));
        return ResponseEntity.ok(Map.of("level", scoreService.getNextLevel(username, subject)));
    }
}
