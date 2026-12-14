package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

import java.util.List;

/**
 * Project use-cases. Accepts request DTOs and returns response DTOs —
 * entities never leave the service layer.
 *
 * Missing records -> ResourceNotFoundException (404),
 * duplicate title for the same owner -> DuplicateResourceException (409).
 */
public interface ProjectService {

    List<ProjectResponseDTO> getAllProjects();

    ProjectResponseDTO getProjectByID(Long projectId);

    List<ProjectResponseDTO> getProjectsBySkill(String skill);

    /**
     * Projects the developer owns or is a member of.
     * Throws ResourceNotFoundException if the developer does not exist.
     */
    List<ProjectResponseDTO> getProjectsByDeveloper(Long developerId);

    ProjectResponseDTO addProject(CreateProjectRequestDTO requestDTO);

    ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO);

    ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO);
}
