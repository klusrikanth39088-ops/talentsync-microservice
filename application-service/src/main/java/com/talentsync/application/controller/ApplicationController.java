package com.talentsync.application.controller;

import com.talentsync.application.client.JobClient;
import com.talentsync.application.client.RecruitmentClient;
import com.talentsync.application.entity.Application;
import com.talentsync.application.repository.ApplicationRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationRepository appRepository;
    private final JobClient jobClient;
    private final RecruitmentClient recruitmentClient;

    public ApplicationController(ApplicationRepository appRepository, JobClient jobClient, RecruitmentClient recruitmentClient) {
        this.appRepository = appRepository;
        this.jobClient = jobClient;
        this.recruitmentClient = recruitmentClient;
    }

    @PostMapping
    public ResponseEntity<?> apply(
            @RequestHeader("X-User-Id") Long candidateId,
            @RequestBody Map<String, Object> req) {
        Long jobId = Long.valueOf(req.get("jobId").toString());

        boolean alreadyApplied = appRepository.findByCandidateId(candidateId).stream()
                .anyMatch(a -> jobId.equals(a.getJobId()));
        if (alreadyApplied) {
            return ResponseEntity.badRequest().body("You have already applied to this job.");
        }

        Map<String, Object> job = jobClient.getJobById(jobId);
        if (job == null || !"OPEN".equals(job.get("status"))) {
            return ResponseEntity.badRequest().body("Job is closed or unavailable");
        }

        Application app = new Application();
        app.setJobId(jobId);
        app.setCandidateId(candidateId);
        app.setResumeUrl(req.get("resumeUrl").toString());
        app.setStatus("APPLIED");
        app.setAppliedAt(LocalDateTime.now());
        return ResponseEntity.ok(appRepository.save(app));
    }

    @GetMapping("/my")
    public List<Application> myApplications(@RequestHeader("X-User-Id") Long candidateId) {
        return appRepository.findByCandidateId(candidateId);
    }

    @GetMapping("/job/{jobId}")
    public List<Application> jobApplications(@PathVariable Long jobId) {
        return appRepository.findByJobId(jobId);
    }

    @GetMapping
    public List<Application> allApplications() {
        return appRepository.findAll();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestParam String status) {
        Application app = appRepository.findById(id).orElseThrow();
        app.setStatus(status);
        Application saved = appRepository.save(app);

        if ("SHORTLISTED".equals(status)) {
            recruitmentClient.initPipeline(Map.of(
                    "applicationId", saved.getId(),
                    "candidateId", saved.getCandidateId(),
                    "jobId", saved.getJobId()));
        }
        return ResponseEntity.ok(saved);
    }
}
