package com.devconnect.DevConnect.dto.skill;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * Bounded representation of a Skill used inside developer/project responses
 * and as the response of the skill endpoints. Never contains the back-reference
 * to developers, so no recursive JSON.
 */
@JsonPropertyOrder({"skillId", "name", "category"})
public class SkillSummaryDTO {

    private Long skillId;
    private String name;
    private String category;

    public SkillSummaryDTO() {
    }

    public SkillSummaryDTO(Long skillId, String name, String category) {
        this.skillId = skillId;
        this.name = name;
        this.category = category;
    }

    public Long getSkillId() {
        return skillId;
    }

    public void setSkillId(Long skillId) {
        this.skillId = skillId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
