package com.campus.logistics.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("asset_borrow")
public class AssetBorrow {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String borrowNo;
    private Long assetId;
    private Long userId;
    private LocalDateTime borrowTime;
    private LocalDateTime expectedReturnTime;
    private LocalDateTime actualReturnTime;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String assetName;
    @TableField(exist = false)
    private String assetCode;
    @TableField(exist = false)
    private String userName;
    @TableField(exist = false)
    private String userPhone;
}
