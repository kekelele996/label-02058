package com.campus.logistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.logistics.entity.DormApplication;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface DormApplicationMapper extends BaseMapper<DormApplication> {
    
    @Select("<script>" +
            "SELECT a.*, u.real_name as user_name, " +
            "CONCAT(b1.building_name, '-', r1.room_no) as from_room_info, " +
            "CONCAT(b2.building_name, '-', r2.room_no) as to_room_info, " +
            "h.real_name as handler_name " +
            "FROM dorm_application a " +
            "LEFT JOIN sys_user u ON a.user_id = u.id " +
            "LEFT JOIN dorm_room r1 ON a.from_room_id = r1.id " +
            "LEFT JOIN dorm_building b1 ON r1.building_id = b1.id " +
            "LEFT JOIN dorm_room r2 ON a.to_room_id = r2.id " +
            "LEFT JOIN dorm_building b2 ON r2.building_id = b2.id " +
            "LEFT JOIN sys_user h ON a.handler_id = h.id " +
            "WHERE 1=1 " +
            "<if test='userId != null'>AND a.user_id = #{userId} </if>" +
            "<if test='type != null'>AND a.type = #{type} </if>" +
            "<if test='status != null'>AND a.status = #{status} </if>" +
            "ORDER BY a.create_time DESC" +
            "</script>")
    IPage<DormApplication> selectApplicationPage(IPage<DormApplication> page, @Param("userId") Long userId,
                                                  @Param("type") Integer type, @Param("status") Integer status);

    @Select("SELECT a.*, u.real_name as user_name, " +
            "CONCAT(b1.building_name, '-', r1.room_no) as from_room_info, " +
            "CONCAT(b2.building_name, '-', r2.room_no) as to_room_info, " +
            "h.real_name as handler_name " +
            "FROM dorm_application a " +
            "LEFT JOIN sys_user u ON a.user_id = u.id " +
            "LEFT JOIN dorm_room r1 ON a.from_room_id = r1.id " +
            "LEFT JOIN dorm_building b1 ON r1.building_id = b1.id " +
            "LEFT JOIN dorm_room r2 ON a.to_room_id = r2.id " +
            "LEFT JOIN dorm_building b2 ON r2.building_id = b2.id " +
            "LEFT JOIN sys_user h ON a.handler_id = h.id " +
            "WHERE a.id = #{id}")
    DormApplication selectApplicationById(@Param("id") Long id);
}
