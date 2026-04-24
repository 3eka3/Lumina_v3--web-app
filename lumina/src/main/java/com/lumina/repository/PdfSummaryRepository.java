package com.lumina.repository;

import com.lumina.model.PdfSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PdfSummaryRepository extends JpaRepository<PdfSummary, Long> {

    List<PdfSummary> findByUsernameOrderByCreatedAtDesc(String username);

    long countByUsername(String username);
}
