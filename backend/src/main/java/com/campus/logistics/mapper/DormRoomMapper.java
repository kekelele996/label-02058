package com.campus.logistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.logistics.entity.DormRoom;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

@Mapper
public interface DormRoomMapper extends BaseMapper<DormRoom> {
    
    @Select("<script>" +
            "SELECT r.*, b.building_name, CONCAT(b.building_name, '-', r.room_no) as full_room_no " +
            "FROM dorm_room r " +
            "LEFT JOIN dorm_building b ON r.building_id = b.id " +
            "WHERE 1=1 " +
            "<if test='buildingId != null'>AND r.building_id = #{buildingId} </if>" +
            "<if test='floor != null'>AND r.floor = #{floor} </if>" +
            "<if test='status != null'>AND r.status = #{status} </if>" +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND r.room_no LIKE CONCAT('%',#{keyword},'%') " +
            "</if>" +
            "ORDER BY b.building_code, r.floor, r.room_no" +
            "</script>")
    IPage<DormRoom> selectRoomPage(IPage<DormRoom> page, @Param("buildingId") Integer buildingId,
                                   @Param("floor") Integer floor, @Param("status") Integer status,
                                   @Param("keyword") String keyword);

    @Select("SELECT r.*, b.building_name, CONCAT(b.building_name, '-', r.room_no) as full_room_no " +
            "FROM dorm_room r " +
            "LEFT JOIN dorm_building b ON r.building_id = b.id " +
            "WHERE r.id = #{id}")
    DormRoom selectRoomById(@Param("id") Long id);

    @Select("SELECT r.*, b.building_name, CONCAT(b.building_name, '-', r.room_no) as full_room_no " +
            "FROM dorm_room r " +
            "LEFT JOIN dorm_building b ON r.building_id = b.id " +
            "WHERE r.status = 1 AND r.current_count < r.capacity")
    List<DormRoom> selectAvailableRooms();

    @Update("UPDATE dorm_room SET current_count = current_count + #{delta} WHERE id = #{id}")
    int updateCurrentCount(@Param("id") Long id, @Param("delta") int delta);

    @Select("SELECT SUM(capacity) as total, SUM(current_count) as occupied FROM dorm_room WHERE status = 1")
    Map<String, Object> selectOccupancyStats();
}
