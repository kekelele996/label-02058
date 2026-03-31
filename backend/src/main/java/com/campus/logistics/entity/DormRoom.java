package com.campus.logistics.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("dorm_room")
public class DormRoom {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Integer buildingId;
    private String roomNo;
    private Integer floor;
    private Integer capacity;
    private Integer currentCount;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String buildingName;
    @TableField(exist = false)
    private String fullRoomNo;
}
