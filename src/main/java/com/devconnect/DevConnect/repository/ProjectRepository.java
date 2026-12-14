package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ProjectRepository provides all database operations for Project entities.
 * Standard CRUD (save, findById, findAll, existsById ...) is inherited from JpaRepository.
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /**
     * Derived Query : duplicate rule — one owner cannot have two projects with the same title.
     * owner.developerId is navigated through the "OwnerDeveloperId" part of the method name.
     */
    boolean existsByOwnerDeveloperIdAndTitleIgnoreCase(Long ownerId, String title);

    /**
     * Same duplicate rule for updates, excluding the project being updated.
     */
    boolean existsByOwnerDeveloperIdAndTitleIgnoreCaseAndProjectIdNot(Long ownerId, String title, Long projectId);

    /**
     * JPQL skill search over the Project.requiredSkills relationship.
     * DISTINCT prevents a project from appearing more than once because of the join.
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.requiredSkills s" +
            " WHERE LOWER(s.name) = LOWER(:skillName)" +
            " ORDER BY p.projectId")
    List<Project> findProjectsBySkill(@Param("skillName") String skillName);

    /**
     * JPQL: every project a developer is involved in — either as the owner
     * (Project.owner) or as a member (Project.members -> ProjectMember.developer).
     * LEFT JOIN keeps owned projects that have no members; DISTINCT removes join duplicates.
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m" +
            " WHERE p.owner.developerId = :developerId" +
            " OR m.developer.developerId = :developerId" +
            " ORDER BY p.projectId")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);
}
