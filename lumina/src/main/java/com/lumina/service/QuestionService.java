package com.lumina.service;

import com.lumina.model.Question;
import com.lumina.repository.QuestionRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class QuestionService {

    private static final int QUESTIONS_PER_QUIZ = 10;
    private final QuestionRepository questionRepo;

    public QuestionService(QuestionRepository questionRepo) {
        this.questionRepo = questionRepo;
    }

    /** Returns QUESTIONS_PER_QUIZ random questions for the given subject+level. */
    public List<Question> getRandomQuestions(String subject, String level) {
        return questionRepo.findRandomBySubjectAndLevel(subject, level, QUESTIONS_PER_QUIZ);
    }

    /** Returns all questions for a subject+level (admin use). */
    public List<Question> getAllQuestions(String subject, String level) {
        return questionRepo.findBySubjectIgnoreCaseAndLevelIgnoreCase(subject, level);
    }

    public Question save(Question q) { return questionRepo.save(q); }

    public boolean hasQuestions(String subject, String level) {
        return questionRepo.existsBySubjectIgnoreCaseAndLevelIgnoreCase(subject, level);
    }

    public int getQuestionsPerQuiz() { return QUESTIONS_PER_QUIZ; }
}
