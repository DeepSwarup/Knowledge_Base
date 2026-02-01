package com.example.knowledge_base.user.dto;

import com.example.knowledge_base.user.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangeUserRoleRequest {

    @NotNull
    private Role role;
}
