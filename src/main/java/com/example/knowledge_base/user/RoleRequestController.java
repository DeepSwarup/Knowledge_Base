package com.example.knowledge_base.user;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/role-requests")
@RequiredArgsConstructor
public class RoleRequestController {

    private final RoleRequestService roleRequestService;

    @PreAuthorize("hasRole('VIEWER')")
    @PostMapping("/editor")
    public ResponseEntity<?> requestEditorRole() {
        roleRequestService.requestEditorRole();
        return ResponseEntity.ok("Editor role request submitted");
    }
}
