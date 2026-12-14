package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Request body for PATCH /api/v1/developers/{id} — PARTIAL update.
 *
 * Every field is optional:
 *   - a field that is omitted OR sent as explicit null is ignored (the stored value stays unchanged);
 *     PATCH therefore cannot clear a value — use PUT to clear optional fields;
 *   - a field with a non-null value replaces the stored value (same validation rules as create);
 *   - skillIds, when present, replaces the whole skill set ([] removes all skills).
 * developerId and createdAt can never be changed by the client.
 */
public class PatchDeveloperRequestDTO {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Pattern(regexp = ".*\\S.*", message = "Name must not be blank")
    private String name;

    @Email(message = "Email must be a valid email address")
    @Pattern(regexp = ".*\\S.*", message = "Email must not be blank")
    private String email;

    @Pattern(
            regexp = "^\\+?[0-9]{10,15}$",
            message = "Phone number must be 10-15 digits, optionally prefixed with +"
    )
    private String phoneNumber;

    @Size(max = 255, message = "Bio must not exceed 255 characters")
    @Pattern(regexp = ".*\\S.*", message = "Bio must not be blank")
    private String bio;

    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @PositiveOrZero(message = "Years of experience cannot be negative")
    @DecimalMax(value = "60", message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    @Pattern(
            regexp = "^[a-zA-Z0-9]([a-zA-Z0-9-]{0,37}[a-zA-Z0-9])?$",
            message = "GitHub username must be 1–39 characters and may only contain " +
                    "alphanumeric characters or single hyphens, and cannot begin or end with a hyphen"
    )
    private String gitHubUrl;

    @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
    private String linkedInUrl;

    private List<Long> skillIds;

    public PatchDeveloperRequestDTO() {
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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public List<Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<Long> skillIds) {
        this.skillIds = skillIds;
    }
}
