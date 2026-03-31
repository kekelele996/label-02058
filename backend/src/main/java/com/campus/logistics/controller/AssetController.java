package com.campus.logistics.controller;

import com.campus.logistics.common.PageResult;
import com.campus.logistics.common.Result;
import com.campus.logistics.dto.AssetBorrowDTO;
import com.campus.logistics.dto.AssetDTO;
import com.campus.logistics.entity.Asset;
import com.campus.logistics.entity.AssetBorrow;
import com.campus.logistics.entity.AssetCategory;
import com.campus.logistics.entity.AssetMaintenance;
import com.campus.logistics.security.SecurityUtils;
import com.campus.logistics.service.AssetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assets")
@RequiredArgsConstructor
public class AssetController {

    private final AssetService assetService;

    @GetMapping
    public Result<PageResult<Asset>> getAssets(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        return Result.success(assetService.getAssets(page, size, categoryId, status, keyword));
    }

    @GetMapping("/{id}")
    public Result<Asset> getAssetById(@PathVariable Long id) {
        return Result.success(assetService.getAssetById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    public Result<Void> createAsset(@Valid @RequestBody AssetDTO dto) {
        assetService.createAsset(dto);
        return Result.success("创建成功", null);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    public Result<Void> updateAsset(@PathVariable Long id, @Valid @RequestBody AssetDTO dto) {
        assetService.updateAsset(id, dto);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    public Result<Void> deleteAsset(@PathVariable Long id) {
        assetService.deleteAsset(id);
        return Result.success("删除成功", null);
    }

    @GetMapping("/categories")
    public Result<List<AssetCategory>> getCategories() {
        return Result.success(assetService.getCategories());
    }

    @GetMapping("/borrows")
    public Result<PageResult<AssetBorrow>> getBorrows(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long assetId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        // 非管理员只能查看自己的借用记录
        if (!SecurityUtils.hasRole("ADMIN", "ASSET_ADMIN")) {
            userId = SecurityUtils.getCurrentUserId();
        }
        return Result.success(assetService.getBorrows(page, size, userId, assetId, status, keyword));
    }

    @GetMapping("/borrows/{id}")
    public Result<AssetBorrow> getBorrowById(@PathVariable Long id) {
        return Result.success(assetService.getBorrowById(id));
    }

    @PostMapping("/borrows")
    public Result<Void> createBorrow(@Valid @RequestBody AssetBorrowDTO dto) {
        assetService.createBorrow(dto);
        return Result.success("借用申请成功", null);
    }

    @PutMapping("/borrows/{id}/return")
    public Result<Void> returnAsset(@PathVariable Long id) {
        assetService.returnAsset(id);
        return Result.success("归还成功", null);
    }

    @GetMapping("/maintenances")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    public Result<PageResult<AssetMaintenance>> getMaintenances(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long assetId,
            @RequestParam(required = false) Integer status) {
        return Result.success(assetService.getMaintenances(page, size, assetId, status));
    }

    @PostMapping("/maintenances")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    public Result<Void> createMaintenance(@Valid @RequestBody AssetMaintenance maintenance) {
        assetService.createMaintenance(maintenance);
        return Result.success("维护记录创建成功", null);
    }

    @PutMapping("/maintenances/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    public Result<Void> completeMaintenance(@PathVariable Long id) {
        assetService.completeMaintenance(id);
        return Result.success("维护完成", null);
    }

    @GetMapping("/statistics/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    public Result<List<Map<String, Object>>> getStatusDistribution() {
        return Result.success(assetService.getStatusDistribution());
    }

    @GetMapping("/statistics/category")
    @PreAuthorize("hasAnyRole('ADMIN', 'ASSET_ADMIN')")
    public Result<List<Map<String, Object>>> getCategoryDistribution() {
        return Result.success(assetService.getCategoryDistribution());
    }
}
