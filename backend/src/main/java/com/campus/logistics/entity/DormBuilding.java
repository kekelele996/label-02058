package com.campus.logistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("dorm_building")
public class DormBuilding {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String buildingName;
    private String buildingCode;
    private Integer floorCount;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
}
