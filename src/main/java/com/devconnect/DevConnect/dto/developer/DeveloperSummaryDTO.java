package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * Bounded developer representation embedded in project responses (e.g. the owner).
 */
@JsonPropertyOrder({"developerId", "name", "email"})
public class DeveloperSummaryDTO {

    private Long developerId;
    private String name;
    private String email;

    public DeveloperSummaryDTO() {
    }

    public DeveloperSummaryDTO(Long developerId, String name, String email) {
        this.developerId = developerId;
        this.name = name;
        this.email = email;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
