package com.campus.logistics.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DormApplicationDTO {
    @NotNull(message = "申请类型不能为空")
    private Integer type;
    
    private Long toRoomId;
    
    private String reason;
}
