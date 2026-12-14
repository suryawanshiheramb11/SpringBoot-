package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for POST /api/v1/projects.
 * projectId, createdAt and updatedAt are server-controlled and therefore not accepted here.
 * The owner is referenced by ID and resolved through DeveloperRepository.
 */
public class CreateProjectRequestDTO {

    @NotBlank(message = "Title is required and must not be blank")
    @Size(max = 150, message = "Title must not exceed 150 characters")
    private String title;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    /**
     * Optional — defaults to OPEN when omitted.
     */
    private ProjectStatus status;

    @NotNull(message = "ownerId is required")
    private Long ownerId;

    /**
     * IDs of existing skills required by the project. Optional.
     */
    private List<Long> skillIds;

    public CreateProjectRequestDTO() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<Long> skillIds) {
        this.skillIds = skillIds;
    }
}
