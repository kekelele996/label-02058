package com.campus.logistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.logistics.entity.AssetBorrow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AssetBorrowMapper extends BaseMapper<AssetBorrow> {
    
    @Select("<script>" +
            "SELECT b.*, a.asset_name, a.asset_code, u.real_name as user_name, u.phone as user_phone " +
            "FROM asset_borrow b " +
            "LEFT JOIN asset a ON b.asset_id = a.id " +
            "LEFT JOIN sys_user u ON b.user_id = u.id " +
            "WHERE 1=1 " +
            "<if test='userId != null'>AND b.user_id = #{userId} </if>" +
            "<if test='assetId != null'>AND b.asset_id = #{assetId} </if>" +
            "<if test='status != null'>AND b.status = #{status} </if>" +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (b.borrow_no LIKE CONCAT('%',#{keyword},'%') " +
            "OR a.asset_name LIKE CONCAT('%',#{keyword},'%')) " +
            "</if>" +
            "ORDER BY b.create_time DESC" +
            "</script>")
    IPage<AssetBorrow> selectBorrowPage(IPage<AssetBorrow> page, @Param("userId") Long userId,
                                        @Param("assetId") Long assetId, @Param("status") Integer status,
                                        @Param("keyword") String keyword);

    @Select("SELECT b.*, a.asset_name, a.asset_code, u.real_name as user_name, u.phone as user_phone " +
            "FROM asset_borrow b " +
            "LEFT JOIN asset a ON b.asset_id = a.id " +
            "LEFT JOIN sys_user u ON b.user_id = u.id " +
            "WHERE b.id = #{id}")
    AssetBorrow selectBorrowById(@Param("id") Long id);
}
