package com.lumina.repository;

import com.lumina.model.Score;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ScoreRepository extends JpaRepository<Score, Long> {

    List<Score> findByUsernameIgnoreCaseOrderByAttemptedAtDesc(String username);

    @Query("SELECT COALESCE(SUM(s.score), 0) FROM Score s WHERE LOWER(s.username) = LOWER(:username)")
    int sumScoreByUsername(@Param("username") String username);

    @Query("SELECT COALESCE(AVG(s.score), 0.0) FROM Score s WHERE LOWER(s.username) = LOWER(:username)")
    double avgScoreByUsername(@Param("username") String username);

    long countByUsernameIgnoreCase(String username);

    // Best score per subject+level for a user
    @Query("SELECT s FROM Score s WHERE LOWER(s.username) = LOWER(:username) AND s.score = (SELECT MAX(s2.score) FROM Score s2 WHERE LOWER(s2.username) = LOWER(:username) AND s2.subject = s.subject AND s2.level = s.level)")
    List<Score> findBestScoresForUser(@Param("username") String username);

    // All distinct dates a user attempted anything (for streak)
    @Query(value = "SELECT DISTINCT DATE(attempted_at) FROM scores WHERE LOWER(username) = LOWER(:username) ORDER BY DATE(attempted_at) DESC", nativeQuery = true)
    List<java.sql.Date> findDistinctAttemptDates(@Param("username") String username);

    // Did user pass a specific subject+level?
    @Query("SELECT COUNT(s) FROM Score s WHERE LOWER(s.username) = LOWER(:username) AND LOWER(s.subject) = LOWER(:subject) AND LOWER(s.level) = LOWER(:level) AND s.score >= 7")
    long countPassesBySubjectAndLevel(@Param("username") String username, @Param("subject") String subject, @Param("level") String level);

    // Leaderboard - top scorers
    @Query(value = "SELECT username, SUM(score) as total FROM scores GROUP BY username ORDER BY total DESC LIMIT 10", nativeQuery = true)
    List<Object[]> findTopScorers();
}
