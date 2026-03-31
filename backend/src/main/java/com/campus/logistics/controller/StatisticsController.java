package com.campus.logistics.controller;

import com.campus.logistics.common.Result;
import com.campus.logistics.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    public Result<Map<String, Object>> getDashboardData() {
        return Result.success(statisticsService.getDashboardData());
    }

    @GetMapping("/repair-trend")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    public Result<List<Map<String, Object>>> getRepairTrend() {
        return Result.success(statisticsService.getRepairTrend());
    }

    @GetMapping("/satisfaction")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    public Result<Map<String, Object>> getSatisfactionStats() {
        return Result.success(statisticsService.getSatisfactionStats());
    }

    @GetMapping("/asset-usage")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    public Result<Map<String, Object>> getAssetUsageStats() {
        return Result.success(statisticsService.getAssetUsageStats());
    }

    @GetMapping("/dorm-occupancy")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> getDormOccupancy() {
        return Result.success(statisticsService.getDormOccupancy());
    }
}
