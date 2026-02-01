package com.example.knowledge_base.user;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/role-requests")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminRoleController {

    private final RoleUpgradeRequestRepository requestRepository;
    private final AdminRoleApprovalService approvalService;

    @GetMapping
    public List<RoleUpgradeRequest> getPendingRequests() {
        return requestRepository.findByStatus(RoleRequestStatus.PENDING);
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<?> approve(@PathVariable Long id) {
        approvalService.approve(id);
        return ResponseEntity.ok("Role upgrade approved");
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<?> reject(@PathVariable Long id) {
        approvalService.reject(id);
        return ResponseEntity.ok("Role upgrade rejected");
    }
}

