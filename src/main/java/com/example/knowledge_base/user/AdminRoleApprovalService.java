package com.example.knowledge_base.user;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AdminRoleApprovalService {

    private final RoleUpgradeRequestRepository requestRepository;
    private final UserRepository userRepository;

    public void approve(Long requestId) {

        RoleUpgradeRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        request.setStatus(RoleRequestStatus.APPROVED);
        request.setResolvedAt(LocalDateTime.now());

        User user = request.getUser();
        user.setRole(request.getRequestedRole());

        userRepository.save(user);
        requestRepository.save(request);
    }

    public void reject(Long requestId) {

        RoleUpgradeRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        request.setStatus(RoleRequestStatus.REJECTED);
        request.setResolvedAt(LocalDateTime.now());

        requestRepository.save(request);
    }
}
