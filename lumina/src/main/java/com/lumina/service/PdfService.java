package com.lumina.service;

import com.lumina.model.PdfChatMessage;
import com.lumina.model.PdfSummary;
import com.lumina.repository.PdfChatRepository;
import com.lumina.repository.PdfSummaryRepository;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Service
public class PdfService {

    // ── Tuning ────────────────────────────────────────────────────
    private static final int AI_INPUT_CHARS   = 2500;  // kept small = fast
    private static final int CHAT_STORE_CHARS = 4000;
    private static final int NUM_QUESTIONS    = 10;

    private final AiService            aiService;
    private final PdfSummaryRepository summaryRepo;
    private final PdfChatRepository    chatRepo;

    private static final List<String> KNOWN_SUBJECTS = List.of(
        "Math", "History", "Biology", "Geography", "English",
        "Physics", "Chemistry", "Computer Science", "Software Engineering",
        "Economics", "Literature", "Philosophy", "Other"
    );

    public PdfService(AiService aiService,
                      PdfSummaryRepository summaryRepo,
                      PdfChatRepository chatRepo) {
        this.aiService   = aiService;
        this.summaryRepo = summaryRepo;
        this.chatRepo    = chatRepo;
    }

    // ══════════════════════════════════════════ PROCESS PDF ════════

    public PdfSummary processPdf(String username, MultipartFile file) throws IOException {

        if (!aiService.isAvailable())
            throw new IOException("Ollama is not running. Start it with: ollama serve");

        // ── 1. Extract and compress text (pure Java, instant) ─────
        String rawText;
        int    pageCount;
        try (PDDocument doc = Loader.loadPDF(file.getBytes())) {
            if (doc.isEncrypted())
                throw new IOException("This PDF is encrypted/password-protected.");
            pageCount = doc.getNumberOfPages();
            PDFTextStripper stripper = new PDFTextStripper();
            rawText = stripper.getText(doc);
        }

        if (rawText == null || rawText.trim().isEmpty())
            throw new IOException("Could not extract text. This may be a scanned image PDF.");

        int    wordCount  = rawText.trim().split("\\s+").length;
        String cleanText  = cleanText(rawText);
        String compressed = extractKeyContent(cleanText, AI_INPUT_CHARS);
        String textForChat = cleanText.length() > CHAT_STORE_CHARS
            ? cleanText.substring(0, CHAT_STORE_CHARS) : cleanText;

        // ── 2. Detect subject + difficulty (1 fast call) ──────────
        // Only 1000 chars input + short output = ~5 sec on phi3:mini
        String sampleText = cleanText.substring(0, Math.min(1000, cleanText.length()));
        String[] detected = detectSubjectAndDifficulty(sampleText);
        String detectedSubject    = detected[0];
        String detectedDifficulty = detected[1];

        // ── 3. Generate summary (1 call, plain text output) ───────
        // Plain text is much faster than JSON — no formatting overhead
        String summary = generateSummary(detectedSubject, detectedDifficulty, compressed);

        // ── 4. Generate questions (1 call, simple JSON array) ─────
        // Separate from summary = smaller output per call = faster
        // Simple flat JSON array is reliable on all models
        String questionsJson = generateQuestions(detectedSubject, detectedDifficulty, compressed);

        // ── 5. Save (instant) ─────────────────────────────────────
        return summaryRepo.save(new PdfSummary(
            username, file.getOriginalFilename(),
            summary, questionsJson,
            detectedSubject, detectedDifficulty,
            wordCount, pageCount,
            textForChat
        ));
    }

    // ══════════════════════════════════════ AI CALLS ══════════════

    private String[] detectSubjectAndDifficulty(String sampleText) {
        // Very short, precise prompt — fast on any model
        String prompt =
            "Reply with ONLY two words separated by a comma.\n" +
            "Word 1: the subject of this document (choose from: " +
            String.join(", ", KNOWN_SUBJECTS) + ")\n" +
            "Word 2: the difficulty level (Easy, Medium, or Hard)\n" +
            "Example reply: Biology, Medium\n" +
            "Reply with nothing else.";

        String raw = aiService.prompt(prompt, sampleText);

        // Parse "Subject, Difficulty"
        String subject    = "Other";
        String difficulty = "Medium";
        if (raw != null && raw.contains(",")) {
            String[] parts = raw.split(",", 2);
            subject    = validateValue(parts[0].trim(), KNOWN_SUBJECTS,                  "Other");
            difficulty = validateValue(parts[1].trim(), List.of("Easy","Medium","Hard"), "Medium");
        } else if (raw != null) {
            // Model didn't follow format — fuzzy match whatever it returned
            subject    = validateValue(raw, KNOWN_SUBJECTS,                  "Other");
            difficulty = validateValue(raw, List.of("Easy","Medium","Hard"), "Medium");
        }
        return new String[]{subject, difficulty};
    }

    private String generateSummary(String subject, String difficulty, String text) {
        // Plain text output — no JSON parsing, no format issues, fast
        String prompt =
            "You are an academic summarizer for students.\n" +
            "Write a clear 3-paragraph summary of this " + subject + " document.\n" +
            "Level: " + difficulty + "\n" +
            "Rules:\n" +
            "- Cover the main topics, key concepts, and important facts\n" +
            "- Write in plain English suitable for students\n" +
            "- Do NOT start with 'This document' or 'This text'\n" +
            "- Do NOT mention AI or truncation\n" +
            "- Output only the summary paragraphs, nothing else";

        String result = aiService.prompt(prompt, text);
        if (result == null || result.startsWith("ERROR") || result.trim().isEmpty())
            return "Summary could not be generated. Please try again.";
        return result.trim();
    }

    private String generateQuestions(String subject, String difficulty, String text) {
        // Simple flat JSON array — easiest format for models to produce reliably
        String prompt =
            "Generate exactly " + NUM_QUESTIONS + " quiz questions about this " +
            subject + " text.\n" +
            "Output ONLY a JSON array in this exact format:\n" +
            "[{\"prompt\":\"Question?\",\"answer\":\"Short answer\",\"difficulty\":\"Easy\"}," +
            "{\"prompt\":\"Question?\",\"answer\":\"Short answer\",\"difficulty\":\"Medium\"}]\n" +
            "Rules:\n" +
            "- Answers must be 1-4 words only\n" +
            "- Mix Easy, Medium and Hard difficulties\n" +
            "- Output ONLY the JSON array, no other text\n" +
            "- Do NOT use markdown code blocks";

        String raw = aiService.prompt(prompt, text);
        return extractJson(raw);
    }

    // ══════════════════════════ EXTRACTIVE COMPRESSION ═════════════

    /**
     * Scores every sentence by term frequency and importance signals,
     * picks the best sentences from throughout the document.
     * Pure Java — runs in milliseconds regardless of document size.
     */
    private String extractKeyContent(String text, int targetChars) {
        if (text.length() <= targetChars) return text;

        String[] sentences = text.split("(?<=[.!?])\\s+");
        if (sentences.length <= 3) return text.substring(0, Math.min(targetChars, text.length()));

        // Build term frequency (excluding stop words)
        Set<String> stopWords = Set.of(
            "the","a","an","and","or","but","in","on","at","to","for","of","with",
            "by","from","is","are","was","were","be","been","have","has","had",
            "do","does","did","will","would","could","should","may","might",
            "it","its","this","that","these","those","i","we","you","he","she",
            "they","what","which","who","how","when","where","their","our","your"
        );
        Map<String, Integer> termFreq = new HashMap<>();
        for (String s : sentences) {
            for (String w : s.toLowerCase().split("[^a-z]+")) {
                if (w.length() > 3 && !stopWords.contains(w))
                    termFreq.merge(w, 1, Integer::sum);
            }
        }

        // Score sentences
        int n = sentences.length;
        int[][] scored = new int[n][2]; // [index, score]
        for (int i = 0; i < n; i++) {
            int score = 0;
            String lower = sentences[i].toLowerCase();
            for (String w : lower.split("[^a-z]+"))
                if (termFreq.containsKey(w)) score += termFreq.get(w);
            // Bonus signals
            if (sentences[i].matches(".*\\d+.*"))   score += 8;   // contains numbers
            if (sentences[i].length() > 60)         score += 5;   // substantial length
            if (i < n * 0.15)                       score += 18;  // intro bonus
            if (i > n * 0.85)                       score += 12;  // conclusion bonus
            scored[i][0] = i;
            scored[i][1] = score;
        }

        // Sort by score
        Arrays.sort(scored, (a, b) -> b[1] - a[1]);

        // Pick top sentences up to target chars
        boolean[] selected = new boolean[n];
        int total = 0;
        for (int[] entry : scored) {
            int idx = entry[0];
            int len = sentences[idx].length() + 1;
            if (total + len > targetChars) break;
            selected[idx] = true;
            total += len;
        }

        // Reconstruct in document order
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < n; i++) {
            if (selected[i]) result.append(sentences[i]).append(" ");
        }
        return result.toString().trim();
    }

    // ══════════════════════════════════════════ CHAT WITH PDF ══════

    public String chat(Long summaryId, String username, String userMessage) {
        PdfSummary summary = summaryRepo.findById(summaryId).orElse(null);
        if (summary == null) return "PDF not found.";
        if (!summary.getUsername().equalsIgnoreCase(username)) return "Access denied.";

        List<PdfChatMessage> history = chatRepo.findBySummaryIdOrderByCreatedAtAsc(summaryId);
        List<Map<String, String>> messages = new ArrayList<>();

        messages.add(Map.of(
            "role",    "system",
            "content",
            "You are a helpful study assistant. Answer ONLY based on the document provided. " +
            "If the answer is not in the document, say so clearly. Be concise.\n" +
            "Document: " + summary.getFileName() + "\n" +
            "Subject: "  + summary.getDetectedSubject() + "\n\n" +
            "Content:\n" + summary.getExtractedText()
        ));

        int start = Math.max(0, history.size() - 20);
        for (int i = start; i < history.size(); i++) {
            PdfChatMessage m = history.get(i);
            messages.add(Map.of("role", m.getRole(), "content", m.getContent()));
        }
        messages.add(Map.of("role", "user", "content", userMessage));

        String response = aiService.chat(messages);
        chatRepo.save(new PdfChatMessage(summaryId, username, "user",      userMessage));
        chatRepo.save(new PdfChatMessage(summaryId, username, "assistant", response));
        return response;
    }

    public List<PdfChatMessage> getChatHistory(Long summaryId, String username) {
        PdfSummary s = summaryRepo.findById(summaryId).orElse(null);
        if (s == null || !s.getUsername().equalsIgnoreCase(username)) return List.of();
        return chatRepo.findBySummaryIdOrderByCreatedAtAsc(summaryId);
    }

    public void clearChat(Long summaryId, String username) {
        PdfSummary s = summaryRepo.findById(summaryId).orElse(null);
        if (s != null && s.getUsername().equalsIgnoreCase(username))
            chatRepo.deleteBySummaryId(summaryId);
    }

    public List<PdfSummary> getSummariesForUser(String username) {
        return summaryRepo.findByUsernameOrderByCreatedAtDesc(username);
    }

    public Optional<PdfSummary> getById(Long id) {
        return summaryRepo.findById(id);
    }

    // ══════════════════════════════════════════════ HELPERS ════════

    private String cleanText(String raw) {
        return raw
            .replaceAll("\\r\\n|\\r", "\n")
            .replaceAll("\\n{3,}", "\n\n")
            .replaceAll("[ \\t]+", " ")
            .replaceAll("\\f", " ")
            .trim();
    }

    private String extractJson(String raw) {
        if (raw == null) return "[]";
        String cleaned = raw
            .replaceAll("(?s)```json\\s*", "")
            .replaceAll("(?s)```\\s*",     "")
            .trim();
        if (cleaned.startsWith("[")) return cleaned;
        int start = cleaned.indexOf('[');
        int end   = cleaned.lastIndexOf(']');
        if (start >= 0 && end > start) return cleaned.substring(start, end + 1);
        return "[]";
    }

    private String validateValue(String value, List<String> valid, String fallback) {
        if (value == null) return fallback;
        String trimmed = value.trim();
        for (String v : valid) if (v.equalsIgnoreCase(trimmed)) return v;
        for (String v : valid) if (trimmed.toLowerCase().contains(v.toLowerCase())) return v;
        return fallback;
    }
}
