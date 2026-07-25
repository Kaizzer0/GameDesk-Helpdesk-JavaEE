package com.garena.helpdesk.mapper;

import com.garena.helpdesk.dto.UserDTO;
import com.garena.helpdesk.entity.User;

public final class UserMapper {

    private UserMapper() {}

    public static UserDTO toDto(User u) {
        if (u == null) return null;
        return UserDTO.builder()
                .id(u.getId())
                .email(u.getEmail())
                .fullName(u.getFullName())
                .role(u.getRole().name())
                .status(u.getStatus().name())
                .avatarUrl(u.getAvatarUrl())
                .currentWorkload(u.getCurrentWorkload())
                .build();
    }
}
