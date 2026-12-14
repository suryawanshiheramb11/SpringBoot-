package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;

/**
 * Converts between Project entities and project DTOs. Used only by the service layer.
 *
 * Relationships (owner, requiredSkills) are NOT handled here: the service resolves
 * ownerId / skillIds through the repositories and assigns the managed entities itself.
 */
public final class ProjectMapper {

    private ProjectMapper() {
    }

    public static Project toEntity(CreateProjectRequestDTO request) {
        Project project = new Project();
        project.setTitle(request.getTitle().trim());
        project.setDescription(request.getDescription());
        project.setStatus(request.getStatus() == null ? ProjectStatus.OPEN : request.getStatus());
        return project;
    }

    /**
     * PUT semantics: every editable scalar field is overwritten.
     */
    public static void applyFullUpdate(UpdateProjectRequestDTO request, Project project) {
        project.setTitle(request.getTitle().trim());
        project.setDescription(request.getDescription());
        project.setStatus(request.getStatus());
    }

    /**
     * PATCH semantics: only non-null fields are applied; null/omitted fields are left unchanged.
     */
    public static void applyPatch(PatchProjectRequestDTO request, Project project) {
        if (request.getTitle() != null) project.setTitle(request.getTitle().trim());
        if (request.getDescription() != null) project.setDescription(request.getDescription());
        if (request.getStatus() != null) project.setStatus(request.getStatus());
    }

    public static ProjectResponseDTO toResponse(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.setProjectId(project.getProjectId());
        response.setTitle(project.getTitle());
        response.setDescription(project.getDescription());
        response.setStatus(project.getStatus());
        response.setOwner(DeveloperMapper.toSummary(project.getOwner()));
        response.setRequiredSkills(SkillMapper.toSummaries(project.getRequiredSkills()));
        response.setMemberCount(project.getMembers() == null ? 0 : project.getMembers().size());
        response.setCreatedAt(project.getCreatedAt());
        response.setUpdatedAt(project.getUpdatedAt());
        return response;
    }
}
