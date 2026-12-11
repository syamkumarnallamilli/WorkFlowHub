package com.workflowhub.backend.team.repository;

import com.workflowhub.backend.team.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeamRepository extends JpaRepository<Team, Long> {

    List<Team> findAllByOrganizationId(Long organizationId);

    Optional<Team> findByIdAndOrganizationId(
            Long teamId,
            Long organizationId
    );

    boolean existsByOrganizationIdAndName(
            Long organizationId,
            String name
    );

    boolean existsByOrganizationIdAndKey(
            Long organizationId,
            String key
    );
}



// findAllByOrganizationId()
//         ↓
// "Show me teams belonging to my organization."

// findByIdAndOrganizationId()
//         ↓
// "Get this team only if it belongs to my organization."

// existsByOrganizationIdAndName()
//         ↓
// "Does this organization already have this team name?"

// existsByOrganizationIdAndKey()
//         ↓
// "Does this organization already have this team key?"