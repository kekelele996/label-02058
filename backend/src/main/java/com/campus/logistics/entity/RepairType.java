package com.campus.logistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("repair_type")
public class RepairType {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String typeName;
    private String description;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime createTime;
}
