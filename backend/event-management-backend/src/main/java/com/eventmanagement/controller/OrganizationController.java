package com.eventmanagement.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.eventmanagement.dto.OrganizationRequest;
import com.eventmanagement.service.OrganizationService;
import org.springframework.security.core.Authentication;
import com.eventmanagement.dto.OrganizationProfileResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/organizations")
@CrossOrigin(origins = "http://localhost:5173")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerOrganization(
            @Valid @RequestBody OrganizationRequest request) {

        String response = organizationService.registerOrganization(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    @GetMapping("/profile")
public ResponseEntity<OrganizationProfileResponse> getProfile(
        Authentication authentication) {

    String email = authentication.getName();

    OrganizationProfileResponse response =
            organizationService.getOrganizationProfile(email);

    return ResponseEntity.ok(response);
}
}