package com.motiongrade.repository;

import com.motiongrade.model.Analysis;
import com.motiongrade.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AnalysisRepository extends JpaRepository<Analysis, Long> {
    List<Analysis> findByUserOrderByCreatedAtDesc(User user);
    Optional<Analysis> findByIdAndUser(Long id, User user);
    List<Analysis> findByUser(User user);
}
