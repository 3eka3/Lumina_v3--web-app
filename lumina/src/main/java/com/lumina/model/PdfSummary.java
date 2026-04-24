package com.lumina.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pdf_summaries")
public class PdfSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String fileName;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String generatedQuestions;

    private String  detectedSubject;
    private String  detectedDifficulty;
    private Integer wordCount;
    private Integer pageCount;

    @Column(columnDefinition = "MEDIUMTEXT")
    private String extractedText;

    private LocalDateTime createdAt;

    public PdfSummary() {}

    public PdfSummary(String username, String fileName,
                      String summary, String generatedQuestions,
                      String detectedSubject, String detectedDifficulty,
                      Integer wordCount, Integer pageCount,
                      String extractedText) {
        this.username           = username;
        this.fileName           = fileName;
        this.summary            = summary;
        this.generatedQuestions = generatedQuestions;
        this.detectedSubject    = detectedSubject;
        this.detectedDifficulty = detectedDifficulty;
        this.wordCount          = wordCount;
        this.pageCount          = pageCount;
        this.extractedText      = extractedText;
        this.createdAt          = LocalDateTime.now();
    }

    public Long          getId()                 { return id; }
    public String        getUsername()           { return username; }
    public String        getFileName()           { return fileName; }
    public String        getSummary()            { return summary; }
    public String        getGeneratedQuestions() { return generatedQuestions; }
    public String        getDetectedSubject()    { return detectedSubject; }
    public String        getDetectedDifficulty() { return detectedDifficulty; }
    public Integer       getWordCount()          { return wordCount; }
    public Integer       getPageCount()          { return pageCount; }
    public String        getExtractedText()      { return extractedText; }
    public LocalDateTime getCreatedAt()          { return createdAt; }
}
