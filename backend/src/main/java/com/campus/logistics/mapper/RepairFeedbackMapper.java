package com.campus.logistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.logistics.entity.RepairFeedback;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface RepairFeedbackMapper extends BaseMapper<RepairFeedback> {
    
    @Select("SELECT rating, COUNT(*) as count FROM repair_feedback GROUP BY rating ORDER BY rating")
    List<Map<String, Object>> selectRatingDistribution();

    @Select("SELECT AVG(rating) as avg_rating FROM repair_feedback")
    Double selectAverageRating();
}
