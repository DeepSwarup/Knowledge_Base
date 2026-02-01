package com.example.knowledge_base.user;


import com.example.knowledge_base.user.dto.ChangeUserRoleRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserRepository userRepository;

    public void changeUserRole(Long userId, Role newRole) {

        if (newRole == Role.ADMIN) {
            throw new RuntimeException("ADMIN role cannot be assigned via API");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setRole(newRole);
        userRepository.save(user);
    }
}

