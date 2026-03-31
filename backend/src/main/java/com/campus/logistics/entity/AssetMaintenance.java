package com.campus.logistics.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("asset_maintenance")
public class AssetMaintenance {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long assetId;
    private Long handlerId;
    private String description;
    private BigDecimal cost;
    private LocalDateTime maintenanceTime;
    private LocalDateTime completeTime;
    private Integer status;
    private Integer previousStatus; // 维护前的资产状态，用于维护完成后恢复
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String assetName;
    @TableField(exist = false)
    private String assetCode;
    @TableField(exist = false)
    private String handlerName;
}
