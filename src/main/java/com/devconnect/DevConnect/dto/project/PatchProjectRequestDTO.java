package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for PATCH /api/v1/projects/{id} — PARTIAL update.
 *
 * Every field is optional:
 *   - a field that is omitted OR sent as explicit null is ignored (the stored value stays unchanged);
 *   - a field with a non-null value replaces the stored value;
 *   - skillIds, when present, replaces the whole required-skill set ([] removes all skills).
 * projectId and createdAt can never be changed by the client.
 */
public class PatchProjectRequestDTO {

    @Size(max = 150, message = "Title must not exceed 150 characters")
    @Pattern(regexp = ".*\\S.*", message = "Title must not be blank")
    private String title;

    @Size(max = 255, message = "Description must not exceed 255 characters")
    @Pattern(regexp = ".*\\S.*", message = "Description must not be blank")
    private String description;

    private ProjectStatus status;

    private Long ownerId;

    private List<Long> skillIds;

    public PatchProjectRequestDTO() {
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
