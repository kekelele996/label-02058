package com.campus.logistics.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserDTO {
    private Long id;
    
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    private String password;
    
    private String realName;
    
    private String phone;
    
    private String email;
    
    private String studentNo;
    
    @NotNull(message = "角色不能为空")
    private Integer roleId;
    
    private Long dormRoomId;
    
    private String avatar;
    
    private Integer status;
}
