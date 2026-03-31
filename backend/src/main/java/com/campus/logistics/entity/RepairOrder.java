package com.campus.logistics.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("repair_order")
public class RepairOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private Integer repairTypeId;
    private String title;
    private String description;
    private String location;
    private String images;
    private Integer status;
    private Long handlerId;
    private LocalDateTime createTime;
    private LocalDateTime assignTime;
    private LocalDateTime completeTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String userName;
    @TableField(exist = false)
    private String userPhone;
    @TableField(exist = false)
    private String typeName;
    @TableField(exist = false)
    private String handlerName;
    @TableField(exist = false)
    private RepairFeedback feedback;
}
