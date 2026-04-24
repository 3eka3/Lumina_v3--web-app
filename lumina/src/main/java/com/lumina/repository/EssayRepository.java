package com.lumina.repository;

import com.lumina.model.Essay;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface EssayRepository extends JpaRepository<Essay, Long> {

    // Returns a list — we take the first one, so duplicates never crash the app
    @Query("SELECT e FROM Essay e WHERE LOWER(e.subject) = LOWER(:subject) AND LOWER(e.level) = LOWER(:level)")
    List<Essay> findAllBySubjectAndLevel(@Param("subject") String subject, @Param("level") String level);

    boolean existsBySubjectIgnoreCaseAndLevelIgnoreCase(String subject, String level);
}