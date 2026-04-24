package com.lumina.service;

import com.lumina.model.Question;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

@Service
public class LearningService {

    public static final List<String> SUBJECTS =
        Collections.unmodifiableList(Arrays.asList("Math","History","Biology","Geography","English"));

    public static final List<String> LEVELS =
        Collections.unmodifiableList(Arrays.asList("Easy","Medium","Hard"));

    public static final int PASS_SCORE = 7;

    private final QuestionService questionService;
    private final ScoreService    scoreService;

    public LearningService(QuestionService questionService, ScoreService scoreService) {
        this.questionService = questionService;
        this.scoreService    = scoreService;
    }

    /** Evaluate submitted answers and persist the score. Returns a QuizResult. */
    public QuizResult submitQuiz(String username, String subject, String level,
                                 Map<Long, String> answers) {
        List<Question> questions = questionService.getAllQuestions(subject, level);
        int score = 0;
        List<Long> correctIds = new ArrayList<>();
        for (Question q : questions) {
            String submitted = answers.getOrDefault(q.getId(), "");
            if (q.isCorrect(submitted)) { score++; correctIds.add(q.getId()); }
        }

        int total         = questionService.getQuestionsPerQuiz();
        boolean passed    = score >= PASS_SCORE;
        int levelIndex    = LEVELS.indexOf(level);
        boolean hasNext   = levelIndex >= 0 && levelIndex < LEVELS.size() - 1;

        scoreService.save(username, subject, level, score, total);
        return new QuizResult(score, total, passed, hasNext, level, subject, correctIds);
    }

    public boolean isValidSubject(String s) { return SUBJECTS.stream().anyMatch(x -> x.equalsIgnoreCase(s)); }
    public boolean isValidLevel(String l)   { return LEVELS.stream().anyMatch(x -> x.equalsIgnoreCase(l)); }

    public static class QuizResult {
        public final int       score;
        public final int       total;
        public final boolean   passed;
        public final boolean   hasNextLevel;
        public final String    level;
        public final String    subject;
        public final String    nextLevel;
        public final List<Long> correctIds;

        public QuizResult(int score, int total, boolean passed, boolean hasNextLevel,
                          String level, String subject, List<Long> correctIds) {
            this.score        = score;
            this.total        = total;
            this.passed       = passed;
            this.hasNextLevel = hasNextLevel;
            this.level        = level;
            this.subject      = subject;
            this.correctIds   = correctIds;
            List<String> lvls = Arrays.asList("Easy","Medium","Hard");
            int idx = lvls.indexOf(level);
            this.nextLevel = (hasNextLevel && idx >= 0) ? lvls.get(idx + 1) : null;
        }
    }
}
