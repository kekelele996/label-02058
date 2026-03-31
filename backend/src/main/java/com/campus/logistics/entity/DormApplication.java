package com.campus.logistics.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("dorm_application")
public class DormApplication {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String applicationNo;
    private Long userId;
    private Integer type;
    private Long fromRoomId;
    private Long toRoomId;
    private String reason;
    private Integer status;
    private Long handlerId;
    private String handleRemark;
    private LocalDateTime createTime;
    private LocalDateTime handleTime;

    @TableField(exist = false)
    private String userName;
    @TableField(exist = false)
    private String fromRoomInfo;
    @TableField(exist = false)
    private String toRoomInfo;
    @TableField(exist = false)
    private String handlerName;
}
