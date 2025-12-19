package com.tourism.dto;

import com.tourism.enums.UserRole;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserInfoResponse {
    private Long id;
    private String username;
    private String email;
    private String phone;
    private String realName;
    private UserRole role;
    private String avatar;
    private Integer status;
    private LocalDateTime createdAt;
}
