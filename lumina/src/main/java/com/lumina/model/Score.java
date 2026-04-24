package com.lumina.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "scores")
public class Score {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String username;

    @Column(nullable = false, length = 100)
    private String subject;

    @Column(nullable = false, length = 20)
    private String level;

    @Column(nullable = false)
    private int score;

    @Column(nullable = false)
    private int total;

    @Column(name = "attempted_at")
    private LocalDateTime attemptedAt = LocalDateTime.now();

    public Score() {}

    public Score(String username, String subject, String level, int score, int total) {
        this.username    = username;
        this.subject     = subject;
        this.level       = level;
        this.score       = score;
        this.total       = total;
        this.attemptedAt = LocalDateTime.now();
    }

    public Long          getId()          { return id; }
    public String        getUsername()    { return username; }
    public String        getSubject()     { return subject; }
    public String        getLevel()       { return level; }
    public int           getScore()       { return score; }
    public int           getTotal()       { return total; }
    public LocalDateTime getAttemptedAt() { return attemptedAt; }

    public void setId(Long id)                  { this.id = id; }
    public void setUsername(String u)           { this.username = u; }
    public void setSubject(String s)            { this.subject = s; }
    public void setLevel(String l)              { this.level = l; }
    public void setScore(int s)                 { this.score = s; }
    public void setTotal(int t)                 { this.total = t; }
    public void setAttemptedAt(LocalDateTime t) { this.attemptedAt = t; }
}
