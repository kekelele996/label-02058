package com.campus.logistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.logistics.entity.AssetMaintenance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AssetMaintenanceMapper extends BaseMapper<AssetMaintenance> {
    
    @Select("<script>" +
            "SELECT m.*, a.asset_name, a.asset_code, u.real_name as handler_name " +
            "FROM asset_maintenance m " +
            "LEFT JOIN asset a ON m.asset_id = a.id " +
            "LEFT JOIN sys_user u ON m.handler_id = u.id " +
            "WHERE 1=1 " +
            "<if test='assetId != null'>AND m.asset_id = #{assetId} </if>" +
            "<if test='status != null'>AND m.status = #{status} </if>" +
            "ORDER BY m.create_time DESC" +
            "</script>")
    IPage<AssetMaintenance> selectMaintenancePage(IPage<AssetMaintenance> page, @Param("assetId") Long assetId,
                                                   @Param("status") Integer status);

    @Select("SELECT m.*, a.asset_name, a.asset_code, u.real_name as handler_name " +
            "FROM asset_maintenance m " +
            "LEFT JOIN asset a ON m.asset_id = a.id " +
            "LEFT JOIN sys_user u ON m.handler_id = u.id " +
            "WHERE m.id = #{id}")
    AssetMaintenance selectMaintenanceById(@Param("id") Long id);
}
