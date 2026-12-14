package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    // Derived Query : SELECT COUNT(*) > 0 FROM skills WHERE LOWER(name) = LOWER(?)
    boolean existsByNameIgnoreCase(String name);
}
