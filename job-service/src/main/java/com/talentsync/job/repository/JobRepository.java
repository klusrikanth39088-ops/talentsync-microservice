package com.talentsync.job.repository;

import com.talentsync.job.entity.JobPosting;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobRepository extends JpaRepository<JobPosting, Long> {
    List<JobPosting> findByStatus(String status);
}
