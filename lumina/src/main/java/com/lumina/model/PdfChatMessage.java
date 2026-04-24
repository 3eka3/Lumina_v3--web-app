package com.lumina.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pdf_chat_messages")
public class PdfChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long   summaryId;   // which PDF this chat belongs to
    private String username;
    private String role;        // "user" or "assistant"

    @Column(columnDefinition = "TEXT")
    private String content;

    private LocalDateTime createdAt;

    public PdfChatMessage() {}

    public PdfChatMessage(Long summaryId, String username, String role, String content) {
        this.summaryId = summaryId;
        this.username  = username;
        this.role      = role;
        this.content   = content;
        this.createdAt = LocalDateTime.now();
    }

    public Long          getId()        { return id; }
    public Long          getSummaryId() { return summaryId; }
    public String        getUsername()  { return username; }
    public String        getRole()      { return role; }
    public String        getContent()   { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
