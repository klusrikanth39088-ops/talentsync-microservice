package com.talentsync.recruitment.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "interview_processes")
public class InterviewProcess {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long applicationId;
    private Long candidateId;
    private Long jobId;
    private String interviewMode;     // ONLINE or OFFLINE
    private String interviewDate;
    private String interviewTime;
    private String meetingLink;       // For ONLINE
    private String interviewLocation; // For OFFLINE
    private String interviewerName;
    private String stage;
    private String offerSalary;

    public InterviewProcess() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getApplicationId() { return applicationId; }
    public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }
    public Long getCandidateId() { return candidateId; }
    public void setCandidateId(Long candidateId) { this.candidateId = candidateId; }
    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }
    public String getInterviewMode() { return interviewMode; }
    public void setInterviewMode(String interviewMode) { this.interviewMode = interviewMode; }
    public String getInterviewDate() { return interviewDate; }
    public void setInterviewDate(String interviewDate) { this.interviewDate = interviewDate; }
    public String getInterviewTime() { return interviewTime; }
    public void setInterviewTime(String interviewTime) { this.interviewTime = interviewTime; }
    public String getMeetingLink() { return meetingLink; }
    public void setMeetingLink(String meetingLink) { this.meetingLink = meetingLink; }
    public String getInterviewLocation() { return interviewLocation; }
    public void setInterviewLocation(String interviewLocation) { this.interviewLocation = interviewLocation; }
    public String getInterviewerName() { return interviewerName; }
    public void setInterviewerName(String interviewerName) { this.interviewerName = interviewerName; }
    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }
    public String getOfferSalary() { return offerSalary; }
    public void setOfferSalary(String offerSalary) { this.offerSalary = offerSalary; }
}
