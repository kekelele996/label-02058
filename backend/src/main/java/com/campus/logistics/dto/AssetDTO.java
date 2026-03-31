package com.campus.logistics.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class AssetDTO {
    private Long id;
    
    @NotBlank(message = "资产编码不能为空")
    private String assetCode;
    
    @NotBlank(message = "资产名称不能为空")
    private String assetName;
    
    @NotNull(message = "资产分类不能为空")
    private Integer categoryId;
    
    private String specification;
    
    private String location;
    
    private Integer status;
    
    private BigDecimal purchasePrice;
    
    private LocalDate purchaseDate;
}
