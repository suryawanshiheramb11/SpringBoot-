package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.model.Developer;

/**
 * Converts between Developer entities and developer DTOs. Used only by the service layer.
 *
 * Relationships (skills) are NOT handled here: the service resolves skill IDs through
 * SkillRepository and assigns the managed entities itself.
 * developerId, createdAt and updatedAt are never copied from a request.
 */
public final class DeveloperMapper {

    private DeveloperMapper() {
    }

    public static Developer toEntity(CreateDeveloperRequestDTO request) {
        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGithubInURL(request.getGitHubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        return developer;
    }

    /**
     * PUT semantics: every editable scalar field is overwritten, including with null.
     */
    public static void applyFullUpdate(UpdateDeveloperRequestDTO request, Developer developer) {
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGithubInURL(request.getGitHubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
    }

    /**
     * PATCH semantics: only non-null fields are applied; null/omitted fields are left unchanged.
     */
    public static void applyPatch(PatchDeveloperRequestDTO request, Developer developer) {
        if (request.getName() != null) developer.setName(request.getName());
        if (request.getEmail() != null) developer.setEmail(request.getEmail());
        if (request.getPhoneNumber() != null) developer.setPhoneNumber(request.getPhoneNumber());
        if (request.getBio() != null) developer.setBio(request.getBio());
        if (request.getCity() != null) developer.setCity(request.getCity());
        if (request.getYearsOfExperience() != null) developer.setYearsOfExperience(request.getYearsOfExperience());
        if (request.getGitHubUrl() != null) developer.setGithubInURL(request.getGitHubUrl());
        if (request.getLinkedInUrl() != null) developer.setLinkedInURL(request.getLinkedInUrl());
    }

    public static DeveloperResponseDTO toResponse(Developer developer) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.setDeveloperId(developer.getDeveloperId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGitHubUrl(developer.getGithubInURL());
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setSkills(SkillMapper.toSummaries(developer.getSkills()));
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }

    public static DeveloperSummaryDTO toSummary(Developer developer) {
        return new DeveloperSummaryDTO(developer.getDeveloperId(), developer.getName(), developer.getEmail());
    }
}
