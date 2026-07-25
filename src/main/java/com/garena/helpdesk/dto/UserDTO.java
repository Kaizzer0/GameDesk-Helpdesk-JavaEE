package com.garena.helpdesk.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Khong bao gio chua passwordHash - dung de tra ve client va luu vao HttpSession. */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserDTO {
    private Long id;
    private String email;
    private String fullName;
    private String role;
    private String status;
    private String avatarUrl;
    private Integer currentWorkload;
}
