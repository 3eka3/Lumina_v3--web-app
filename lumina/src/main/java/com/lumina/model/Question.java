package com.lumina.model;

import jakarta.persistence.*;

@Entity
@Table(name = "questions")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String subject;   // e.g. "Math"

    @Column(nullable = false, length = 20)
    private String level;     // "Easy", "Medium", "Hard"

    @Column(nullable = false, length = 500)
    private String prompt;    // the question text

    @Column(nullable = false, length = 300)
    private String answer;    // canonical answer (lowercased on save)

    // ── Constructors ──────────────────────────────────────────────────────────
    public Question() {}

    public Question(String subject, String level, String prompt, String answer) {
        this.subject = subject;
        this.level   = level;
        this.prompt  = prompt;
        this.answer  = answer == null ? "" : answer.trim().toLowerCase();
    }

    // ── Business logic ────────────────────────────────────────────────────────
    public boolean isCorrect(String userInput) {
        if (userInput == null) return false;
        return userInput.trim().toLowerCase().equals(answer);
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────
    public Long   getId()      { return id; }
    public String getSubject() { return subject; }
    public String getLevel()   { return level; }
    public String getPrompt()  { return prompt; }
    public String getAnswer()  { return answer; }

    public void setId(Long id)           { this.id = id; }
    public void setSubject(String s)     { this.subject = s; }
    public void setLevel(String l)       { this.level = l; }
    public void setPrompt(String p)      { this.prompt = p; }
    public void setAnswer(String a)      { this.answer = a == null ? "" : a.trim().toLowerCase(); }
}
