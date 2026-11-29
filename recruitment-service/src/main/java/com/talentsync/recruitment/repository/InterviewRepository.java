package com.talentsync.recruitment.repository;

import com.talentsync.recruitment.entity.InterviewProcess;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface InterviewRepository extends JpaRepository<InterviewProcess, Long> {
    Optional<InterviewProcess> findByApplicationId(Long applicationId);
}
