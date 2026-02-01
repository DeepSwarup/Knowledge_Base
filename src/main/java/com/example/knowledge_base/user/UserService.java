package com.example.knowledge_base.user;


import com.example.knowledge_base.user.dto.SignupRequest;
import com.example.knowledge_base.user.dto.SignupResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public SignupResponse signup(SignupRequest request) {
        // Check if username exists
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.VIEWER)
                .enabled(true)
                .build();

        userRepository.save(user);

        return SignupResponse.builder()
                .message("User registered successfully")
                .build();
    }
}
