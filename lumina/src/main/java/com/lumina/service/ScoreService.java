package com.lumina.service;

import com.lumina.model.Score;
import com.lumina.repository.ScoreRepository;
import org.springframework.stereotype.Service;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

@Service
public class ScoreService {

    private final ScoreRepository scoreRepo;

    public ScoreService(ScoreRepository scoreRepo) {
        this.scoreRepo = scoreRepo;
    }

    public Score save(String username, String subject, String level, int score, int total) {
        return scoreRepo.save(new Score(username, subject, level, score, total));
    }

    public List<Score> getScoresForUser(String username) {
        return scoreRepo.findByUsernameIgnoreCaseOrderByAttemptedAtDesc(username);
    }

    public List<Score> getBestScoresForUser(String username) {
        return scoreRepo.findBestScoresForUser(username);
    }

    public int    getTotalScore(String username)   { return scoreRepo.sumScoreByUsername(username); }
    public double getAverageScore(String username) { return scoreRepo.avgScoreByUsername(username); }
    public long   getAttemptCount(String username) { return scoreRepo.countByUsernameIgnoreCase(username); }

    public boolean hasPassed(String username, String subject, String level) {
        return scoreRepo.countPassesBySubjectAndLevel(username, subject, level) > 0;
    }

    /** Returns current login streak in days */
    public int getStreak(String username) {
        List<Date> dates = scoreRepo.findDistinctAttemptDates(username);
        if (dates.isEmpty()) return 0;
        LocalDate today     = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        LocalDate first     = dates.get(0).toLocalDate();
        // streak only counts if they studied today or yesterday
        if (!first.equals(today) && !first.equals(yesterday)) return 0;
        int streak = 1;
        for (int i = 1; i < dates.size(); i++) {
            LocalDate prev = dates.get(i - 1).toLocalDate();
            LocalDate curr = dates.get(i).toLocalDate();
            if (prev.minusDays(1).equals(curr)) streak++;
            else break;
        }
        return streak;
    }

    /** Returns leaderboard: list of {username, total} */
    public List<Map<String,Object>> getLeaderboard() {
        List<Object[]> rows = scoreRepo.findTopScorers();
        List<Map<String,Object>> result = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            Object[] row = rows.get(i);
            Map<String,Object> m = new LinkedHashMap<>();
            m.put("rank",     i + 1);
            m.put("username", row[0]);
            m.put("total",    ((Number) row[1]).intValue());
            result.add(m);
        }
        return result;
    }

    /** Returns progress map: subject -> { easy: passed, medium: passed, hard: passed, bestScores: {} } */
    public Map<String,Object> getProgressMap(String username) {
        String[] subjects = {"Math","History","Biology","Geography","English"};
        String[] levels   = {"Easy","Medium","Hard"};
        Map<String,Object> progress = new LinkedHashMap<>();
        for (String subject : subjects) {
            Map<String,Object> subjectData = new LinkedHashMap<>();
            int completedLevels = 0;
            for (String level : levels) {
                boolean passed = hasPassed(username, subject, level);
                subjectData.put(level.toLowerCase(), passed);
                if (passed) completedLevels++;
            }
            subjectData.put("completedLevels", completedLevels);
            progress.put(subject, subjectData);
        }
        return progress;
    }

    /** Returns the next level a user should attempt for a subject */
    public String getNextLevel(String username, String subject) {
        if (!hasPassed(username, subject, "Easy"))   return "Easy";
        if (!hasPassed(username, subject, "Medium")) return "Medium";
        return "Hard";
    }
}
