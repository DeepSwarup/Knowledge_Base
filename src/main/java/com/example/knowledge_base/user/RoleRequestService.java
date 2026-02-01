package com.example.knowledge_base.user;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoleRequestService {

    private final RoleUpgradeRequestRepository requestRepository;

    public void requestEditorRole() {

        User currentUser = (User) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        if (currentUser.getRole() != Role.VIEWER) {
            throw new RuntimeException("Only VIEWER can request role upgrade");
        }

        boolean exists = requestRepository
                .findByUserIdAndStatus(
                        currentUser.getId(),
                        RoleRequestStatus.PENDING
                ).isPresent();

        if (exists) {
            throw new RuntimeException("Request already pending");
        }

        RoleUpgradeRequest request = RoleUpgradeRequest.builder()
                .user(currentUser)
                .requestedRole(Role.EDITOR)
                .status(RoleRequestStatus.PENDING)
                .build();

        requestRepository.save(request);
    }
}
