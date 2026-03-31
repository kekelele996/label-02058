package com.campus.logistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.logistics.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    @Select("<script>" +
            "SELECT u.*, r.role_name, r.role_code, " +
            "CONCAT(b.building_name, '-', d.room_no) as dorm_info " +
            "FROM sys_user u " +
            "LEFT JOIN sys_role r ON u.role_id = r.id " +
            "LEFT JOIN dorm_room d ON u.dorm_room_id = d.id " +
            "LEFT JOIN dorm_building b ON d.building_id = b.id " +
            "WHERE u.deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (u.username LIKE CONCAT('%',#{keyword},'%') " +
            "OR u.real_name LIKE CONCAT('%',#{keyword},'%') " +
            "OR u.student_no LIKE CONCAT('%',#{keyword},'%')) " +
            "</if>" +
            "<if test='roleId != null'>" +
            "AND u.role_id = #{roleId} " +
            "</if>" +
            "<if test='status != null'>" +
            "AND u.status = #{status} " +
            "</if>" +
            "ORDER BY u.create_time DESC" +
            "</script>")
    IPage<User> selectUserPage(IPage<User> page, @Param("keyword") String keyword, 
                               @Param("roleId") Integer roleId, @Param("status") Integer status);

    @Select("SELECT u.*, r.role_name, r.role_code, " +
            "CONCAT(b.building_name, '-', d.room_no) as dorm_info " +
            "FROM sys_user u " +
            "LEFT JOIN sys_role r ON u.role_id = r.id " +
            "LEFT JOIN dorm_room d ON u.dorm_room_id = d.id " +
            "LEFT JOIN dorm_building b ON d.building_id = b.id " +
            "WHERE u.id = #{id} AND u.deleted = 0")
    User selectUserById(@Param("id") Long id);

    @Select("SELECT u.*, r.role_name, r.role_code, " +
            "CONCAT(b.building_name, '-', d.room_no) as dorm_info " +
            "FROM sys_user u " +
            "LEFT JOIN sys_role r ON u.role_id = r.id " +
            "LEFT JOIN dorm_room d ON u.dorm_room_id = d.id " +
            "LEFT JOIN dorm_building b ON d.building_id = b.id " +
            "WHERE u.username = #{username} AND u.deleted = 0")
    User selectByUsername(@Param("username") String username);
}
