package com.lumina.controller;

import com.lumina.model.PdfChatMessage;
import com.lumina.model.PdfSummary;
import com.lumina.service.AiService;
import com.lumina.service.PdfService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@RequestMapping("/api/pdf")
public class PdfController {

    private final PdfService pdfService;
    private final AiService  aiService;

    public PdfController(PdfService pdfService, AiService aiService) {
        this.pdfService = pdfService;
        this.aiService  = aiService;
    }

    // ── Upload PDF ────────────────────────────────────────────────
    @PostMapping("/upload")
    public ResponseEntity<?> upload(
        @RequestParam("file") MultipartFile file,
        HttpSession session
    ) {
        String username = (String) session.getAttribute("username");
        if (username == null) return unauth();
        if (file.isEmpty()) return bad("No file uploaded.");

        String ct = file.getContentType();
        String fn = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase() : "";
        if ((ct == null || !ct.equals("application/pdf")) && !fn.endsWith(".pdf"))
            return bad("Only PDF files are accepted.");

        try {
            PdfSummary result = pdfService.processPdf(username, file);
            return ResponseEntity.ok(toMap(result, false));
        } catch (Exception e) {
            String msg = e.getMessage() != null ? e.getMessage() : "Unknown error";
            return ResponseEntity.status(500).body(Map.of("error", msg));
        }
    }

    // ── Get history ───────────────────────────────────────────────
    @GetMapping("/history")
    public ResponseEntity<?> history(HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) return unauth();
        List<PdfSummary> list = pdfService.getSummariesForUser(username);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (PdfSummary s : list) rows.add(toMap(s, false));
        return ResponseEntity.ok(Map.of("summaries", rows));
    }

    // ── Get single summary (with full text for chat) ──────────────
    @GetMapping("/{id}")
    public ResponseEntity<?> getSummary(@PathVariable Long id, HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) return unauth();
        return pdfService.getById(id)
            .filter(s -> s.getUsername().equalsIgnoreCase(username))
            .map(s -> ResponseEntity.ok(toMap(s, false)))
            .orElse(ResponseEntity.notFound().build());
    }

    // ── Chat with PDF ─────────────────────────────────────────────
    @PostMapping("/{id}/chat")
    public ResponseEntity<?> chat(
        @PathVariable Long id,
        @RequestBody Map<String, String> body,
        HttpSession session
    ) {
        String username = (String) session.getAttribute("username");
        if (username == null) return unauth();
        String message = body.get("message");
        if (message == null || message.trim().isEmpty())
            return bad("Message cannot be empty.");
        String response = pdfService.chat(id, username, message.trim());
        return ResponseEntity.ok(Map.of("response", response, "role", "assistant"));
    }

    // ── Get chat history ──────────────────────────────────────────
    @GetMapping("/{id}/chat")
    public ResponseEntity<?> chatHistory(@PathVariable Long id, HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) return unauth();
        List<PdfChatMessage> msgs = pdfService.getChatHistory(id, username);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (PdfChatMessage m : msgs) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("role",      m.getRole());
            row.put("content",   m.getContent());
            row.put("createdAt", m.getCreatedAt().toString());
            rows.add(row);
        }
        return ResponseEntity.ok(Map.of("messages", rows));
    }

    // ── Clear chat ────────────────────────────────────────────────
    @DeleteMapping("/{id}/chat")
    public ResponseEntity<?> clearChat(@PathVariable Long id, HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) return unauth();
        pdfService.clearChat(id, username);
        return ResponseEntity.ok(Map.of("cleared", true));
    }

    // ── Ollama status ─────────────────────────────────────────────
    @GetMapping("/status")
    public ResponseEntity<?> status(HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) return unauth();
        boolean up = aiService.isAvailable();
        return ResponseEntity.ok(Map.of(
            "ollamaAvailable", up,
            "model",   aiService.getModel(),
            "message", up ? "Ollama is running with model: " + aiService.getModel()
                          : "Ollama is not running. Start it with: ollama serve"
        ));
    }

    // ── Helpers ───────────────────────────────────────────────────
    private Map<String, Object> toMap(PdfSummary s, boolean includeText) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id",                s.getId());
        m.put("fileName",          s.getFileName());
        m.put("summary",           s.getSummary());
        m.put("questions",         s.getGeneratedQuestions());
        m.put("detectedSubject",   s.getDetectedSubject()    != null ? s.getDetectedSubject()    : "Other");
        m.put("detectedDifficulty",s.getDetectedDifficulty() != null ? s.getDetectedDifficulty() : "Medium");
        m.put("wordCount",         s.getWordCount()          != null ? s.getWordCount()          : 0);
        m.put("pageCount",         s.getPageCount()          != null ? s.getPageCount()          : 0);
        m.put("createdAt",         s.getCreatedAt().toString());
        return m;
    }

    private ResponseEntity<?> unauth() {
        return ResponseEntity.status(401).body(Map.of("error", "Not logged in."));
    }
    private ResponseEntity<?> bad(String msg) {
        return ResponseEntity.badRequest().body(Map.of("error", msg));
    }
}
