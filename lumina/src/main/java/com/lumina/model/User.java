package com.lumina.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    @Column(nullable = false)
    private String password;   // stored as BCrypt hash

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    // ── Constructors ──────────────────────────────────────────────────────────
    public User() {}

    public User(String username, String password) {
        this.username  = username;
        this.password  = password;
        this.createdAt = LocalDateTime.now();
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────
    public Long          getId()          { return id; }
    public String        getUsername()    { return username; }
    public String        getPassword()    { return password; }
    public LocalDateTime getCreatedAt()   { return createdAt; }

    public void setId(Long id)                    { this.id = id; }
    public void setUsername(String username)      { this.username = username; }
    public void setPassword(String password)      { this.password = password; }
    public void setCreatedAt(LocalDateTime t)     { this.createdAt = t; }
}
