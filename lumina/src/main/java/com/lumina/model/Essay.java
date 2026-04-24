package com.lumina.model;

import jakarta.persistence.*;

@Entity
@Table(name = "essays")
public class Essay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String subject;

    @Column(nullable = false, length = 20)
    private String level;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    // ── Constructors ──────────────────────────────────────────────────────────
    public Essay() {}

    public Essay(String subject, String level, String title, String content) {
        this.subject = subject;
        this.level   = level;
        this.title   = title;
        this.content = content;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────
    public Long   getId()      { return id; }
    public String getSubject() { return subject; }
    public String getLevel()   { return level; }
    public String getTitle()   { return title; }
    public String getContent() { return content; }

    public void setId(Long id)         { this.id = id; }
    public void setSubject(String s)   { this.subject = s; }
    public void setLevel(String l)     { this.level = l; }
    public void setTitle(String t)     { this.title = t; }
    public void setContent(String c)   { this.content = c; }
}
