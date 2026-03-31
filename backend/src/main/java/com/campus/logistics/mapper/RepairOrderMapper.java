package com.campus.logistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.logistics.entity.RepairOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface RepairOrderMapper extends BaseMapper<RepairOrder> {
    
    @Select("<script>" +
            "SELECT o.*, u.real_name as user_name, u.phone as user_phone, " +
            "t.type_name, h.real_name as handler_name " +
            "FROM repair_order o " +
            "LEFT JOIN sys_user u ON o.user_id = u.id " +
            "LEFT JOIN repair_type t ON o.repair_type_id = t.id " +
            "LEFT JOIN sys_user h ON o.handler_id = h.id " +
            "WHERE 1=1 " +
            "<if test='userId != null'>AND o.user_id = #{userId} </if>" +
            "<if test='status != null'>AND o.status = #{status} </if>" +
            "<if test='typeId != null'>AND o.repair_type_id = #{typeId} </if>" +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (o.order_no LIKE CONCAT('%',#{keyword},'%') " +
            "OR o.title LIKE CONCAT('%',#{keyword},'%')) " +
            "</if>" +
            "ORDER BY o.create_time DESC" +
            "</script>")
    IPage<RepairOrder> selectOrderPage(IPage<RepairOrder> page, @Param("userId") Long userId,
                                       @Param("status") Integer status, @Param("typeId") Integer typeId,
                                       @Param("keyword") String keyword);

    @Select("SELECT o.*, u.real_name as user_name, u.phone as user_phone, " +
            "t.type_name, h.real_name as handler_name " +
            "FROM repair_order o " +
            "LEFT JOIN sys_user u ON o.user_id = u.id " +
            "LEFT JOIN repair_type t ON o.repair_type_id = t.id " +
            "LEFT JOIN sys_user h ON o.handler_id = h.id " +
            "WHERE o.id = #{id}")
    RepairOrder selectOrderById(@Param("id") Long id);

    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') as month, COUNT(*) as count " +
            "FROM repair_order " +
            "WHERE create_time >= DATE_SUB(NOW(), INTERVAL 12 MONTH) " +
            "GROUP BY DATE_FORMAT(create_time, '%Y-%m') " +
            "ORDER BY month")
    List<Map<String, Object>> selectMonthlyTrend();

    @Select("SELECT t.type_name, COUNT(*) as count " +
            "FROM repair_order o " +
            "LEFT JOIN repair_type t ON o.repair_type_id = t.id " +
            "GROUP BY o.repair_type_id, t.type_name")
    List<Map<String, Object>> selectTypeDistribution();
}
