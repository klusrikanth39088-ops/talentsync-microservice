package com.talentsync.application.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@FeignClient(name = "RECRUITMENT-SERVICE")
public interface RecruitmentClient {
    @PostMapping("/api/recruitment/init")
    void initPipeline(@RequestBody Map<String, Object> payload);
}
