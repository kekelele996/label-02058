package com.campus.logistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.logistics.entity.Announcement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AnnouncementMapper extends BaseMapper<Announcement> {
    
    @Select("<script>" +
            "SELECT a.*, u.real_name as publisher_name " +
            "FROM announcement a " +
            "LEFT JOIN sys_user u ON a.publisher_id = u.id " +
            "WHERE 1=1 " +
            "<if test='type != null'>AND a.type = #{type} </if>" +
            "<if test='status != null'>AND a.status = #{status} </if>" +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND a.title LIKE CONCAT('%',#{keyword},'%') " +
            "</if>" +
            "ORDER BY a.is_top DESC, a.publish_time DESC" +
            "</script>")
    IPage<Announcement> selectAnnouncementPage(IPage<Announcement> page, @Param("type") Integer type,
                                                @Param("status") Integer status, @Param("keyword") String keyword);

    @Select("SELECT a.*, u.real_name as publisher_name " +
            "FROM announcement a " +
            "LEFT JOIN sys_user u ON a.publisher_id = u.id " +
            "WHERE a.id = #{id}")
    Announcement selectAnnouncementById(@Param("id") Long id);
}
