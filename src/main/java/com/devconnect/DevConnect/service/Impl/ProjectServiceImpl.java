package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillService skillService;

    ProjectServiceImpl(ProjectRepository projectRepository,
                       DeveloperRepository developerRepository,
                       SkillService skillService) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillService = skillService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll(Sort.by("projectId")).stream()
                .map(ProjectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectByID(Long projectId) {
        return ProjectMapper.toResponse(findProjectOrThrow(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findProjectsBySkill(skill.trim()).stream()
                .map(ProjectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloper(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id: " + developerId);
        }
        return projectRepository.findProjectsByDeveloperId(developerId).stream()
                .map(ProjectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO addProject(CreateProjectRequestDTO requestDTO) {
        Developer owner = findOwnerOrThrow(requestDTO.getOwnerId());

        //Duplicate Check — same owner cannot have two projects with the same title
        if (projectRepository.existsByOwnerDeveloperIdAndTitleIgnoreCase(
                owner.getDeveloperId(), requestDTO.getTitle().trim())) {
            throw new DuplicateResourceException(
                    "Developer " + owner.getDeveloperId() + " already owns a project titled '"
                            + requestDTO.getTitle() + "'");
        }

        Project project = ProjectMapper.toEntity(requestDTO);
        project.setOwner(owner);
        project.setRequiredSkills(skillService.resolveSkills(requestDTO.getSkillIds()));

        return ProjectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        Project existing = findProjectOrThrow(projectId);
        Developer owner = findOwnerOrThrow(requestDTO.getOwnerId());

        ensureUniqueTitle(projectId, owner.getDeveloperId(), requestDTO.getTitle());

        ProjectMapper.applyFullUpdate(requestDTO, existing);
        existing.setOwner(owner);
        existing.setRequiredSkills(skillService.resolveSkills(requestDTO.getSkillIds()));

        return ProjectMapper.toResponse(projectRepository.saveAndFlush(existing));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        Project existing = findProjectOrThrow(projectId);

        Developer owner = requestDTO.getOwnerId() != null
                ? findOwnerOrThrow(requestDTO.getOwnerId())
                : existing.getOwner();
        String title = requestDTO.getTitle() != null ? requestDTO.getTitle() : existing.getTitle();

        if (requestDTO.getOwnerId() != null || requestDTO.getTitle() != null) {
            ensureUniqueTitle(projectId, owner.getDeveloperId(), title);
        }

        ProjectMapper.applyPatch(requestDTO, existing);
        existing.setOwner(owner);
        if (requestDTO.getSkillIds() != null) {
            existing.setRequiredSkills(skillService.resolveSkills(requestDTO.getSkillIds()));
        }

        return ProjectMapper.toResponse(projectRepository.saveAndFlush(existing));
    }

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Project not found with id: " + projectId));
    }

    private Developer findOwnerOrThrow(Long ownerId) {
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Owner developer not found with id: " + ownerId));
    }

    private void ensureUniqueTitle(Long projectId, Long ownerId, String title) {
        if (projectRepository.existsByOwnerDeveloperIdAndTitleIgnoreCaseAndProjectIdNot(
                ownerId, title.trim(), projectId)) {
            throw new DuplicateResourceException(
                    "Developer " + ownerId + " already owns a project titled '" + title + "'");
        }
    }
}
