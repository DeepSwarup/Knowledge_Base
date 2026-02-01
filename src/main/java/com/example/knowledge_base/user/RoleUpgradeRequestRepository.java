package com.example.knowledge_base.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoleUpgradeRequestRepository extends JpaRepository<RoleUpgradeRequest, Long> {

    List<RoleUpgradeRequest> findByStatus(RoleRequestStatus status);

    Optional<RoleUpgradeRequest> findByUserIdAndStatus(
            Long userId,
            RoleRequestStatus status
    );
}
