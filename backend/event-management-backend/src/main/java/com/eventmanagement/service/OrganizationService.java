package com.eventmanagement.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.eventmanagement.dto.OrganizationRequest;
import com.eventmanagement.dto.OrganizationProfileResponse;
import com.eventmanagement.entity.Organization;
import com.eventmanagement.repository.OrganizationRepository;

@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;

    public OrganizationService(
            OrganizationRepository organizationRepository,
            PasswordEncoder passwordEncoder) {

        this.organizationRepository = organizationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public String registerOrganization(OrganizationRequest request) {

        if (organizationRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        Organization organization = new Organization();

        organization.setOrganizationName(request.getOrganizationName());
        organization.setEmail(request.getEmail());

        // Encrypt password before saving
        organization.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        organizationRepository.save(organization);

        return "Organization registered successfully";
    }
    public OrganizationProfileResponse getOrganizationProfile(String email) {

    Organization organization = organizationRepository
            .findByEmail(email)
            .orElseThrow(() ->
                    new RuntimeException("Organization not found"));

    return new OrganizationProfileResponse(
            organization.getId(),
            organization.getOrganizationName(),
            organization.getEmail()
    );
}
}