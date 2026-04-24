package com.lumina.service;

import com.lumina.model.Essay;
import com.lumina.repository.EssayRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class EssayService {

    private final EssayRepository essayRepo;

    public EssayService(EssayRepository essayRepo) {
        this.essayRepo = essayRepo;
    }

    public Optional<Essay> getEssay(String subject, String level) {
        List<Essay> results = essayRepo.findAllBySubjectAndLevel(subject, level);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public Essay save(Essay essay) { return essayRepo.save(essay); }

    public boolean hasEssay(String subject, String level) {
        return essayRepo.existsBySubjectIgnoreCaseAndLevelIgnoreCase(subject, level);
    }
}