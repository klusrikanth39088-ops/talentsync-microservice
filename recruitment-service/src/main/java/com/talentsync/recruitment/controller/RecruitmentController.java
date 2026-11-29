package com.talentsync.recruitment.controller;

import com.talentsync.recruitment.client.ApplicationClient;
import com.talentsync.recruitment.entity.InterviewProcess;
import com.talentsync.recruitment.repository.InterviewRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/recruitment")
public class RecruitmentController {

    private final InterviewRepository repository;
    private final ApplicationClient applicationClient;

    public RecruitmentController(InterviewRepository repository, ApplicationClient applicationClient) {
        this.repository = repository;
        this.applicationClient = applicationClient;
    }

    @PostMapping("/init")
    public ResponseEntity<?> initPipeline(@RequestBody Map<String, Object> req) {
        Long appId = Long.valueOf(req.get("applicationId").toString());
        InterviewProcess process = repository.findByApplicationId(appId).orElseGet(InterviewProcess::new);
        process.setApplicationId(appId);
        if (req.get("candidateId") != null) {
            process.setCandidateId(Long.valueOf(req.get("candidateId").toString()));
        }
        if (req.get("jobId") != null) {
            process.setJobId(Long.valueOf(req.get("jobId").toString()));
        }
        process.setStage("SHORTLISTED");
        return ResponseEntity.ok(repository.save(process));
    }

    @PostMapping("/schedule/{applicationId}")
    public ResponseEntity<?> scheduleInterview(@PathVariable Long applicationId, @RequestBody Map<String, String> req) {
        InterviewProcess process = repository.findByApplicationId(applicationId)
                .orElseGet(() -> {
                    InterviewProcess p = new InterviewProcess();
                    p.setApplicationId(applicationId);
                    return p;
                });

        process.setInterviewMode(req.get("interviewMode"));
        process.setInterviewDate(req.get("interviewDate"));
        process.setInterviewTime(req.get("interviewTime"));
        process.setMeetingLink(req.get("meetingLink"));
        process.setInterviewLocation(req.get("interviewLocation"));
        process.setInterviewerName(req.get("interviewerName"));
        process.setStage("INTERVIEW_SCHEDULED");

        InterviewProcess saved = repository.save(process);
        try {
            applicationClient.syncStatus(applicationId, "INTERVIEWING");
        } catch (Exception ignored) {
        }
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/application/{applicationId}")
    public ResponseEntity<?> getByApplicationId(@PathVariable Long applicationId) {
        return repository.findByApplicationId(applicationId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/offer/{applicationId}")
    public ResponseEntity<?> extendOffer(@PathVariable Long applicationId, @RequestBody Map<String, String> req) {
        InterviewProcess process = repository.findByApplicationId(applicationId)
                .orElseGet(() -> {
                    InterviewProcess p = new InterviewProcess();
                    p.setApplicationId(applicationId);
                    return p;
                });

        process.setOfferSalary(req.get("offerSalary"));
        process.setStage("OFFER_EXTENDED");

        InterviewProcess saved = repository.save(process);
        try {
            applicationClient.syncStatus(applicationId, "OFFERED");
        } catch (Exception ignored) {
        }
        return ResponseEntity.ok(saved);
    }
}
