package com.talentsync.job;

import com.talentsync.job.controller.JobController;
import com.talentsync.job.entity.JobPosting;
import com.talentsync.job.repository.JobRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

class JobServiceApplicationTests {

    private final JobRepository jobRepository = Mockito.mock(JobRepository.class);
    private final JobController jobController = new JobController(jobRepository);

    @Test
    void testCreateJobAsRecruiter() {
        JobPosting job = new JobPosting();
        job.setTitle("Java Developer");
        job.setDepartment("Engineering");
        job.setLocation("Hyderabad");
        job.setSalaryRange("14 LPA");

        Mockito.when(jobRepository.save(any(JobPosting.class))).thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<?> response = jobController.createJob(101L, "RECRUITER", job);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        JobPosting saved = (JobPosting) response.getBody();
        assertNotNull(saved);
        assertEquals("OPEN", saved.getStatus());
        assertEquals(101L, saved.getRecruiterId());
    }

    @Test
    void testCreateJobForbiddenForCandidate() {
        JobPosting job = new JobPosting();
        job.setTitle("Java Developer");

        ResponseEntity<?> response = jobController.createJob(202L, "CANDIDATE", job);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void testGetAllJobs() {
        JobPosting job = new JobPosting();
        job.setTitle("Backend Engineer");
        job.setStatus("OPEN");

        Mockito.when(jobRepository.findAll()).thenReturn(List.of(job));

        List<JobPosting> jobs = jobController.getAllJobs();
        assertEquals(1, jobs.size());
        assertEquals("Backend Engineer", jobs.get(0).getTitle());
    }
}
