package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * HTTP layer for projects. Only binds input, delegates to the service and
 * picks the status code. Missing projects/owners/skills (404) and duplicate
 * titles (409) are raised by the service and translated by GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponseDTO>> getAllProjects() {
        List<ProjectResponseDTO> allProjects = projectService.getAllProjects();

        if(allProjects.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(allProjects);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> getProjectByID(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectByID(id));
    }

    // Query Parameter : /api/v1/projects/search?skill=Java
    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectsBySkill(@RequestParam String skill) {
        List<ProjectResponseDTO> projects = projectService.getProjectsBySkill(skill);

        if(projects.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(projects);
    }

    @PostMapping
    public ResponseEntity<ProjectResponseDTO> addProject(@Valid @RequestBody CreateProjectRequestDTO request) {
        ProjectResponseDTO responseDTO = projectService.addProject(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDTO.getProjectId())
                .toUri();

        return ResponseEntity.created(location).body(responseDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> replaceProject(@PathVariable Long id,
                                                             @Valid @RequestBody UpdateProjectRequestDTO request) {
        return ResponseEntity.ok(projectService.replaceProject(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> updateProject(@PathVariable Long id,
                                                            @Valid @RequestBody PatchProjectRequestDTO request) {
        return ResponseEntity.ok(projectService.updateProject(id, request));
    }
}
