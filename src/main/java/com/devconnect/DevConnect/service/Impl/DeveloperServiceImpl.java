package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillService skillService;

    DeveloperServiceImpl(DeveloperRepository developerRepository, SkillService skillService) {
        this.developerRepository = developerRepository;
        this.skillService = skillService;
    }


    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll(Sort.by("developerId")).stream()
                .map(DeveloperMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        return DeveloperMapper.toResponse(findDeveloperOrThrow(developerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.findDevelopersBySkill(skill.trim()).stream()
                .map(DeveloperMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        //Duplicate Check
        if (developerRepository.existsByEmailOrPhoneNumber(requestDTO.getEmail(),
                requestDTO.getPhoneNumber())) {
            throw new DuplicateResourceException(
                    "A developer with this email or phone number already exists");
        }
        if (requestDTO.getGitHubUrl() != null
                && developerRepository.existsByGithubInURL(requestDTO.getGitHubUrl())) {
            throw new DuplicateResourceException("A developer with this GitHub username already exists");
        }
        if (requestDTO.getLinkedInUrl() != null
                && developerRepository.existsByLinkedInURL(requestDTO.getLinkedInUrl())) {
            throw new DuplicateResourceException("A developer with this LinkedIn URL already exists");
        }

        Developer newDeveloper = DeveloperMapper.toEntity(requestDTO);
        newDeveloper.setSkills(skillService.resolveSkills(requestDTO.getSkillIds()));

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return DeveloperMapper.toResponse(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        Developer existing = findDeveloperOrThrow(developerId);

        ensureUnique(developerId, requestDTO.getEmail(), requestDTO.getPhoneNumber(),
                requestDTO.getGitHubUrl(), requestDTO.getLinkedInUrl());

        DeveloperMapper.applyFullUpdate(requestDTO, existing);
        existing.setSkills(skillService.resolveSkills(requestDTO.getSkillIds()));

        return DeveloperMapper.toResponse(developerRepository.saveAndFlush(existing));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        Developer existing = findDeveloperOrThrow(developerId);

        ensureUnique(developerId, requestDTO.getEmail(), requestDTO.getPhoneNumber(),
                requestDTO.getGitHubUrl(), requestDTO.getLinkedInUrl());

        DeveloperMapper.applyPatch(requestDTO, existing);
        if (requestDTO.getSkillIds() != null) {
            existing.setSkills(skillService.resolveSkills(requestDTO.getSkillIds()));
        }

        return DeveloperMapper.toResponse(developerRepository.saveAndFlush(existing));
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer not found with id: " + developerId));
    }

    /**
     * Uniqueness rules for updates: a value may not belong to a DIFFERENT developer.
     * null values are skipped (not being changed by a PATCH / cleared by a PUT).
     */
    private void ensureUnique(Long developerId, String email, String phoneNumber,
                              String gitHubUrl, String linkedInUrl) {
        if (email != null && developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw new DuplicateResourceException("Email is already used by another developer");
        }
        if (phoneNumber != null
                && developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new DuplicateResourceException("Phone number is already used by another developer");
        }
        if (gitHubUrl != null
                && developerRepository.existsByGithubInURLAndDeveloperIdNot(gitHubUrl, developerId)) {
            throw new DuplicateResourceException("GitHub username is already used by another developer");
        }
        if (linkedInUrl != null
                && developerRepository.existsByLinkedInURLAndDeveloperIdNot(linkedInUrl, developerId)) {
            throw new DuplicateResourceException("LinkedIn URL is already used by another developer");
        }
    }
}
