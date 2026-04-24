package com.lumina.dto;

import java.util.List;

public class SubmitQuizRequest {
    public String subject;
    public String level;
    // Each entry: { "questionId": 5, "answer": "paris" }
    public List<AnswerEntry> answers;

    public static class AnswerEntry {
        public Long   questionId;
        public String answer;
    }
}
