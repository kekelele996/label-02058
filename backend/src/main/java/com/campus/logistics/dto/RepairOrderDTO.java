package com.campus.logistics.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RepairOrderDTO {
    private Long id;
    
    @NotNull(message = "报修类型不能为空")
    private Integer repairTypeId;
    
    @NotBlank(message = "报修标题不能为空")
    private String title;
    
    private String description;
    
    @NotBlank(message = "报修地点不能为空")
    private String location;
    
    private String images;
}
