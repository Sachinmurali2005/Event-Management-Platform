package com.eventmanagement.dto;

public class OrganizationProfileResponse {

    private Long id;
    private String organizationName;
    private String email;

    public OrganizationProfileResponse(
            Long id,
            String organizationName,
            String email) {

        this.id = id;
        this.organizationName = organizationName;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public String getEmail() {
        return email;
    }
}