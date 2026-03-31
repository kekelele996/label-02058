package com.campus.logistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.logistics.entity.Asset;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface AssetMapper extends BaseMapper<Asset> {
    
    @Select("<script>" +
            "SELECT a.*, c.category_name " +
            "FROM asset a " +
            "LEFT JOIN asset_category c ON a.category_id = c.id " +
            "WHERE a.deleted = 0 " +
            "<if test='categoryId != null'>AND a.category_id = #{categoryId} </if>" +
            "<if test='status != null'>AND a.status = #{status} </if>" +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (a.asset_code LIKE CONCAT('%',#{keyword},'%') " +
            "OR a.asset_name LIKE CONCAT('%',#{keyword},'%')) " +
            "</if>" +
            "ORDER BY a.create_time DESC" +
            "</script>")
    IPage<Asset> selectAssetPage(IPage<Asset> page, @Param("categoryId") Integer categoryId,
                                 @Param("status") Integer status, @Param("keyword") String keyword);

    @Select("SELECT a.*, c.category_name " +
            "FROM asset a " +
            "LEFT JOIN asset_category c ON a.category_id = c.id " +
            "WHERE a.id = #{id} AND a.deleted = 0")
    Asset selectAssetById(@Param("id") Long id);

    @Select("SELECT status, COUNT(*) as count FROM asset WHERE deleted = 0 GROUP BY status")
    List<Map<String, Object>> selectStatusDistribution();

    @Select("SELECT c.category_name, COUNT(*) as count " +
            "FROM asset a " +
            "LEFT JOIN asset_category c ON a.category_id = c.id " +
            "WHERE a.deleted = 0 " +
            "GROUP BY a.category_id, c.category_name")
    List<Map<String, Object>> selectCategoryDistribution();
}
