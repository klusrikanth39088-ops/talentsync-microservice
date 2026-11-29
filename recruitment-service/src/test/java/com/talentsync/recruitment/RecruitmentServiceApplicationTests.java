package com.talentsync.recruitment;

import com.talentsync.recruitment.client.ApplicationClient;
import com.talentsync.recruitment.controller.RecruitmentController;
import com.talentsync.recruitment.entity.InterviewProcess;
import com.talentsync.recruitment.repository.InterviewRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecruitmentControllerTest {

    @Mock
    private InterviewRepository repository;

    @Mock
    private ApplicationClient applicationClient;

    @InjectMocks
    private RecruitmentController controller;

    @Test
    void scheduleInterviewShouldSyncStatusWithApplicationService() {
        InterviewProcess process = new InterviewProcess();
        process.setId(1L);
        process.setApplicationId(10L);
        process.setStage("SHORTLISTED");

        when(repository.findByApplicationId(10L)).thenReturn(Optional.of(process));
        when(repository.save(any(InterviewProcess.class))).thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<?> response = controller.scheduleInterview(10L, Map.of(
                "interviewDate", "2026-12-05 11:00 AM",
                "interviewerName", "Tech Lead"
        ));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(applicationClient, times(1)).syncStatus(10L, "INTERVIEWING");
    }

    @Test
    void extendOfferShouldUpdateStageAndSyncOfferedStatus() {
        InterviewProcess process = new InterviewProcess();
        process.setId(1L);
        process.setApplicationId(10L);
        process.setStage("INTERVIEW_SCHEDULED");

        when(repository.findByApplicationId(10L)).thenReturn(Optional.of(process));
        when(repository.save(any(InterviewProcess.class))).thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<?> response = controller.extendOffer(10L, Map.of("offerSalary", "16.5 LPA"));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        InterviewProcess updated = (InterviewProcess) response.getBody();
        assertEquals("OFFER_EXTENDED", updated.getStage());
        assertEquals("16.5 LPA", updated.getOfferSalary());
        verify(applicationClient, times(1)).syncStatus(10L, "OFFERED");
    }
}
