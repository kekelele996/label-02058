package com.campus.logistics.controller;

import com.campus.logistics.common.PageResult;
import com.campus.logistics.common.Result;
import com.campus.logistics.dto.RepairFeedbackDTO;
import com.campus.logistics.dto.RepairOrderDTO;
import com.campus.logistics.entity.RepairOrder;
import com.campus.logistics.entity.RepairType;
import com.campus.logistics.security.SecurityUtils;
import com.campus.logistics.service.RepairService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/repairs")
@RequiredArgsConstructor
public class RepairController {

    private final RepairService repairService;

    @GetMapping
    public Result<PageResult<RepairOrder>> getOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer typeId,
            @RequestParam(required = false) String keyword) {
        // 非管理员和维修人员只能查看自己的工单
        if (!SecurityUtils.hasRole("ADMIN", "REPAIR")) {
            userId = SecurityUtils.getCurrentUserId();
        }
        return Result.success(repairService.getOrders(page, size, userId, status, typeId, keyword));
    }

    @GetMapping("/{id}")
    public Result<RepairOrder> getOrderById(@PathVariable Long id) {
        return Result.success(repairService.getOrderById(id));
    }

    @PostMapping
    public Result<Void> createOrder(@Valid @RequestBody RepairOrderDTO dto) {
        repairService.createOrder(dto);
        return Result.success("报修提交成功", null);
    }

    @PutMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'REPAIR')")
    public Result<Void> assignOrder(@PathVariable Long id, @RequestParam Long handlerId) {
        repairService.assignOrder(id, handlerId);
        return Result.success("分配成功", null);
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'REPAIR')")
    public Result<Void> completeOrder(@PathVariable Long id) {
        repairService.completeOrder(id);
        return Result.success("完成成功", null);
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long id) {
        repairService.cancelOrder(id);
        return Result.success("取消成功", null);
    }

    @PostMapping("/{id}/feedback")
    public Result<Void> submitFeedback(@PathVariable Long id, @Valid @RequestBody RepairFeedbackDTO dto) {
        repairService.submitFeedback(id, dto);
        return Result.success("评价提交成功", null);
    }

    @GetMapping("/types")
    public Result<List<RepairType>> getTypes() {
        return Result.success(repairService.getTypes());
    }

    @GetMapping("/statistics/trend")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<Map<String, Object>>> getMonthlyTrend() {
        return Result.success(repairService.getMonthlyTrend());
    }

    @GetMapping("/statistics/type-distribution")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<Map<String, Object>>> getTypeDistribution() {
        return Result.success(repairService.getTypeDistribution());
    }

    @GetMapping("/statistics/rating")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<Map<String, Object>>> getRatingDistribution() {
        return Result.success(repairService.getRatingDistribution());
    }
}
