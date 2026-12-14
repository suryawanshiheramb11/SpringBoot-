package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.skill.CreateSkillRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;
import com.devconnect.DevConnect.service.SkillService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Minimal skill catalogue so developers/projects can reference skills by ID.
 */
@RestController
@RequestMapping("/api/v1/skills")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    @GetMapping
    public ResponseEntity<List<SkillSummaryDTO>> getAllSkills() {
        List<SkillSummaryDTO> skills = skillService.getAllSkills();

        if(skills.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(skills);
    }

    @PostMapping
    public ResponseEntity<SkillSummaryDTO> addSkill(@Valid @RequestBody CreateSkillRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(skillService.addSkill(request));
    }
}
