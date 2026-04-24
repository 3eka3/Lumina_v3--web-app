package com.lumina.controller;

import com.lumina.dto.SubmitQuizRequest;
import com.lumina.model.Essay;
import com.lumina.model.Question;
import com.lumina.service.EssayService;
import com.lumina.service.LearningService;
import com.lumina.service.QuestionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/learning")
public class LearningController {

    private final EssayService    essayService;
    private final QuestionService questionService;
    private final LearningService learningService;

    public LearningController(EssayService e, QuestionService q, LearningService l) {
        this.essayService = e;
        this.questionService = q;
        this.learningService = l;
    }

    @GetMapping("/subjects")
    public ResponseEntity<?> subjects() {
        return ResponseEntity.ok(LearningService.SUBJECTS);
    }

    @GetMapping("/essay/{subject}/{level}")
    public ResponseEntity<?> essay(@PathVariable String subject,
                                   @PathVariable String level,
                                   HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null)
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in."));

        Optional<Essay> essay = essayService.getEssay(subject, level);
        if (essay.isEmpty())
            return ResponseEntity.status(404)
                    .body(Map.of("error", "Essay not found for " + subject + " / " + level));

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("title",   essay.get().getTitle());
        resp.put("content", essay.get().getContent());
        resp.put("subject", subject);
        resp.put("level",   level);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/quiz/{subject}/{level}")
    public ResponseEntity<?> quiz(@PathVariable String subject,
                                  @PathVariable String level,
                                  HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null)
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in."));

        List<Question> questions = questionService.getRandomQuestions(subject, level);
        if (questions.isEmpty())
            return ResponseEntity.status(404)
                    .body(Map.of("error", "No questions found for " + subject + " / " + level));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Question q : questions) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id",     q.getId());
            m.put("prompt", q.getPrompt());
            result.add(m);
        }
        return ResponseEntity.ok(Map.of("questions", result, "subject", subject, "level", level));
    }

    @PostMapping("/quiz/submit")
    public ResponseEntity<?> submit(@RequestBody SubmitQuizRequest req,
                                    HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null)
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in."));

        Map<Long, String> answers = new HashMap<>();
        if (req.answers != null) {
            for (SubmitQuizRequest.AnswerEntry e : req.answers)
                answers.put(e.questionId, e.answer);
        }

        LearningService.QuizResult result =
                learningService.submitQuiz(username, req.subject, req.level, answers);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("score",        result.score);
        resp.put("total",        result.total);
        resp.put("passed",       result.passed);
        resp.put("hasNextLevel", result.hasNextLevel);
        resp.put("nextLevel",    result.nextLevel);
        resp.put("passScore",    LearningService.PASS_SCORE);
        resp.put("level",        result.level);
        resp.put("subject",      result.subject);
        return ResponseEntity.ok(resp);
    }
}