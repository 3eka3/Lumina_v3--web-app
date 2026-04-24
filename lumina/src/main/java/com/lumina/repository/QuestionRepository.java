package com.lumina.repository;

import com.lumina.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findBySubjectIgnoreCaseAndLevelIgnoreCase(String subject, String level);

    @Query(value = "SELECT * FROM questions WHERE LOWER(subject) = LOWER(:subject) AND LOWER(level) = LOWER(:level) ORDER BY RAND() LIMIT :n", nativeQuery = true)
    List<Question> findRandomBySubjectAndLevel(@Param("subject") String subject,
                                               @Param("level")   String level,
                                               @Param("n")       int n);

    boolean existsBySubjectIgnoreCaseAndLevelIgnoreCase(String subject, String level);
}
