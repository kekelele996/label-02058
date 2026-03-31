package com.campus.logistics.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.logistics.entity.*;
import com.campus.logistics.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final UserMapper userMapper;
    private final RepairOrderMapper repairOrderMapper;
    private final RepairFeedbackMapper feedbackMapper;
    private final DormRoomMapper dormRoomMapper;
    private final AssetMapper assetMapper;
    private final AnnouncementMapper announcementMapper;

    public Map<String, Object> getDashboardData() {
        Map<String, Object> data = new HashMap<>();

        // 用户统计
        long userCount = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getDeleted, 0));
        data.put("userCount", userCount);

        // 报修统计
        long repairTotal = repairOrderMapper.selectCount(new LambdaQueryWrapper<>());
        long repairPending = repairOrderMapper.selectCount(new LambdaQueryWrapper<RepairOrder>()
                .eq(RepairOrder::getStatus, 0));
        long repairProcessing = repairOrderMapper.selectCount(new LambdaQueryWrapper<RepairOrder>()
                .eq(RepairOrder::getStatus, 1));
        long repairCompleted = repairOrderMapper.selectCount(new LambdaQueryWrapper<RepairOrder>()
                .eq(RepairOrder::getStatus, 2));
        data.put("repairTotal", repairTotal);
        data.put("repairPending", repairPending);
        data.put("repairProcessing", repairProcessing);
        data.put("repairCompleted", repairCompleted);

        // 宿舍统计
        Map<String, Object> occupancy = dormRoomMapper.selectOccupancyStats();
        data.put("dormTotal", occupancy.get("total"));
        data.put("dormOccupied", occupancy.get("occupied"));

        // 资产统计
        long assetTotal = assetMapper.selectCount(new LambdaQueryWrapper<Asset>().eq(Asset::getDeleted, 0));
        long assetAvailable = assetMapper.selectCount(new LambdaQueryWrapper<Asset>()
                .eq(Asset::getDeleted, 0).eq(Asset::getStatus, 1));
        data.put("assetTotal", assetTotal);
        data.put("assetAvailable", assetAvailable);

        // 公告统计
        long announcementCount = announcementMapper.selectCount(new LambdaQueryWrapper<Announcement>()
                .eq(Announcement::getStatus, 1));
        data.put("announcementCount", announcementCount);

        // 平均满意度
        Double avgRating = feedbackMapper.selectAverageRating();
        data.put("avgRating", avgRating != null ? avgRating : 0);

        return data;
    }

    public List<Map<String, Object>> getRepairTrend() {
        return repairOrderMapper.selectMonthlyTrend();
    }

    public Map<String, Object> getSatisfactionStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("distribution", feedbackMapper.selectRatingDistribution());
        stats.put("average", feedbackMapper.selectAverageRating());
        return stats;
    }

    public Map<String, Object> getAssetUsageStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("statusDistribution", assetMapper.selectStatusDistribution());
        stats.put("categoryDistribution", assetMapper.selectCategoryDistribution());
        return stats;
    }

    public Map<String, Object> getDormOccupancy() {
        return dormRoomMapper.selectOccupancyStats();
    }
}
