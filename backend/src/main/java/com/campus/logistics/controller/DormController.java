package com.campus.logistics.controller;

import com.campus.logistics.common.PageResult;
import com.campus.logistics.common.Result;
import com.campus.logistics.dto.DormApplicationDTO;
import com.campus.logistics.entity.DormApplication;
import com.campus.logistics.entity.DormBuilding;
import com.campus.logistics.entity.DormRoom;
import com.campus.logistics.security.SecurityUtils;
import com.campus.logistics.service.DormService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dorms")
@RequiredArgsConstructor
public class DormController {

    private final DormService dormService;

    @GetMapping("/buildings")
    public Result<List<DormBuilding>> getBuildings() {
        return Result.success(dormService.getBuildings());
    }

    @GetMapping("/rooms")
    public Result<PageResult<DormRoom>> getRooms(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer buildingId,
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        return Result.success(dormService.getRooms(page, size, buildingId, floor, status, keyword));
    }

    @GetMapping("/rooms/{id}")
    public Result<DormRoom> getRoomById(@PathVariable Long id) {
        return Result.success(dormService.getRoomById(id));
    }

    @GetMapping("/rooms/available")
    public Result<List<DormRoom>> getAvailableRooms() {
        return Result.success(dormService.getAvailableRooms());
    }

    @PostMapping("/rooms")
    @PreAuthorize("hasAnyRole('ADMIN', 'DORM_ADMIN')")
    public Result<Void> createRoom(@Valid @RequestBody DormRoom room) {
        dormService.createRoom(room);
        return Result.success("创建成功", null);
    }

    @PutMapping("/rooms/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DORM_ADMIN')")
    public Result<Void> updateRoom(@PathVariable Long id, @Valid @RequestBody DormRoom room) {
        dormService.updateRoom(id, room);
        return Result.success("更新成功", null);
    }

    @GetMapping("/applications")
    public Result<PageResult<DormApplication>> getApplications(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status) {
        // 非管理员只能查看自己的申请
        if (!SecurityUtils.hasRole("ADMIN", "DORM_ADMIN")) {
            userId = SecurityUtils.getCurrentUserId();
        }
        return Result.success(dormService.getApplications(page, size, userId, type, status));
    }

    @GetMapping("/applications/{id}")
    public Result<DormApplication> getApplicationById(@PathVariable Long id) {
        return Result.success(dormService.getApplicationById(id));
    }

    @PostMapping("/applications")
    public Result<Void> createApplication(@Valid @RequestBody DormApplicationDTO dto) {
        dormService.createApplication(dto);
        return Result.success("申请提交成功", null);
    }

    @PutMapping("/applications/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'DORM_ADMIN')")
    public Result<Void> approveApplication(
            @PathVariable Long id,
            @RequestParam boolean approved,
            @RequestParam(required = false) String remark) {
        dormService.approveApplication(id, approved, remark);
        return Result.success(approved ? "审批通过" : "审批拒绝", null);
    }

    @GetMapping("/my-info")
    public Result<DormRoom> getMyDormInfo() {
        return Result.success(dormService.getMyDormInfo());
    }

    @GetMapping("/statistics/occupancy")
    @PreAuthorize("hasAnyRole('ADMIN', 'DORM_ADMIN')")
    public Result<Map<String, Object>> getOccupancyStats() {
        return Result.success(dormService.getOccupancyStats());
    }
}
