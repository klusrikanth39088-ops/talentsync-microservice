package com.talentsync.application;

import com.talentsync.application.client.JobClient;
import com.talentsync.application.client.RecruitmentClient;
import com.talentsync.application.controller.ApplicationController;
import com.talentsync.application.entity.Application;
import com.talentsync.application.repository.ApplicationRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

class ApplicationServiceApplicationTests {

    private final ApplicationRepository appRepository = Mockito.mock(ApplicationRepository.class);
    private final JobClient jobClient = Mockito.mock(JobClient.class);
    private final RecruitmentClient recruitmentClient = Mockito.mock(RecruitmentClient.class);
    private final ApplicationController controller = new ApplicationController(appRepository, jobClient, recruitmentClient);

    @Test
    void testApplyWhenJobIsOpen() {
        Mockito.when(jobClient.getJobById(1L)).thenReturn(Map.of("id", 1L, "status", "OPEN"));
        Mockito.when(appRepository.save(any(Application.class))).thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<?> response = controller.apply(50L, Map.of("jobId", 1L, "resumeUrl", "https://resume.link"));
        assertEquals(HttpStatus.OK, response.getStatusCode());

        Application saved = (Application) response.getBody();
        assertNotNull(saved);
        assertEquals("APPLIED", saved.getStatus());
        assertEquals(50L, saved.getCandidateId());
    }

    @Test
    void testApplyRejectedWhenJobIsClosed() {
        Mockito.when(jobClient.getJobById(2L)).thenReturn(Map.of("id", 2L, "status", "CLOSED"));

        ResponseEntity<?> response = controller.apply(50L, Map.of("jobId", 2L, "resumeUrl", "https://resume.link"));
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
