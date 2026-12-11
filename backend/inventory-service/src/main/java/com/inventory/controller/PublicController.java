package com.inventory.controller;

import com.inventory.dto.ApiResponse;
import com.inventory.dto.PublicOverviewResponse;
import com.inventory.service.PublicShowcaseService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public")
@CrossOrigin(originPatterns = "http://localhost:*")
public class PublicController {

    private final PublicShowcaseService publicShowcaseService;

    public PublicController(PublicShowcaseService publicShowcaseService) {
        this.publicShowcaseService = publicShowcaseService;
    }

    @GetMapping("/overview")
    public ApiResponse<PublicOverviewResponse> overview() {
        return ApiResponse.ok("Public inventory overview loaded", publicShowcaseService.getOverview());
    }
}
