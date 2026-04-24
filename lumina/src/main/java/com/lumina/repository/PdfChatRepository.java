package com.lumina.repository;

import com.lumina.model.PdfChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PdfChatRepository extends JpaRepository<PdfChatMessage, Long> {
    List<PdfChatMessage> findBySummaryIdOrderByCreatedAtAsc(Long summaryId);
    void deleteBySummaryId(Long summaryId);
}
