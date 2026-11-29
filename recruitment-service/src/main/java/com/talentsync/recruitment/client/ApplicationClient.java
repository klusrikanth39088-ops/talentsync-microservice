package com.talentsync.recruitment.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "APPLICATION-SERVICE")
public interface ApplicationClient {
    @PatchMapping("/api/applications/{id}/status")
    void syncStatus(@PathVariable("id") Long id, @RequestParam("status") String status);
}
