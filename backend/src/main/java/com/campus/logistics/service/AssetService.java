package com.campus.logistics.service;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.logistics.common.BusinessException;
import com.campus.logistics.common.PageResult;
import com.campus.logistics.dto.AssetBorrowDTO;
import com.campus.logistics.dto.AssetDTO;
import com.campus.logistics.entity.Asset;
import com.campus.logistics.entity.AssetBorrow;
import com.campus.logistics.entity.AssetCategory;
import com.campus.logistics.entity.AssetMaintenance;
import com.campus.logistics.mapper.AssetBorrowMapper;
import com.campus.logistics.mapper.AssetCategoryMapper;
import com.campus.logistics.mapper.AssetMaintenanceMapper;
import com.campus.logistics.mapper.AssetMapper;
import com.campus.logistics.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssetService {

    private final AssetMapper assetMapper;
    private final AssetCategoryMapper categoryMapper;
    private final AssetBorrowMapper borrowMapper;
    private final AssetMaintenanceMapper maintenanceMapper;

    public PageResult<Asset> getAssets(int page, int size, Integer categoryId, Integer status, String keyword) {
        IPage<Asset> pageParam = new Page<>(page, size);
        IPage<Asset> result = assetMapper.selectAssetPage(pageParam, categoryId, status, keyword);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    public Asset getAssetById(Long id) {
        Asset asset = assetMapper.selectAssetById(id);
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        return asset;
    }

    @Transactional
    public void createAsset(AssetDTO dto) {
        // 检查资产编码是否重复
        Asset existing = assetMapper.selectOne(new LambdaQueryWrapper<Asset>()
                .eq(Asset::getAssetCode, dto.getAssetCode()));
        if (existing != null) {
            throw new BusinessException("资产编码已存在");
        }

        Asset asset = new Asset();
        asset.setAssetCode(dto.getAssetCode());
        asset.setAssetName(dto.getAssetName());
        asset.setCategoryId(dto.getCategoryId());
        asset.setSpecification(dto.getSpecification());
        asset.setLocation(dto.getLocation());
        asset.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        asset.setPurchasePrice(dto.getPurchasePrice());
        asset.setPurchaseDate(dto.getPurchaseDate());

        assetMapper.insert(asset);
        log.info("创建资产: {}", asset.getAssetCode());
    }

    @Transactional
    public void updateAsset(Long id, AssetDTO dto) {
        Asset asset = assetMapper.selectById(id);
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }

        // 检查资产编码是否被其他资产使用
        if (!asset.getAssetCode().equals(dto.getAssetCode())) {
            Asset existing = assetMapper.selectOne(new LambdaQueryWrapper<Asset>()
                    .eq(Asset::getAssetCode, dto.getAssetCode()));
            if (existing != null) {
                throw new BusinessException("资产编码已存在");
            }
        }

        Integer oldStatus = asset.getStatus();
        Integer newStatus = dto.getStatus();

        asset.setAssetCode(dto.getAssetCode());
        asset.setAssetName(dto.getAssetName());
        asset.setCategoryId(dto.getCategoryId());
        asset.setSpecification(dto.getSpecification());
        asset.setLocation(dto.getLocation());
        if (newStatus != null) {
            asset.setStatus(newStatus);
        }
        asset.setPurchasePrice(dto.getPurchasePrice());

        // 如果资产原来是借出状态(3)，现在改成其他状态，需要同步更新借用记录
        if (oldStatus == 3 && newStatus != null && newStatus != 3) {
            // 找到该资产未归还的借用记录，标记为已归还
            AssetBorrow borrow = borrowMapper.selectOne(new LambdaQueryWrapper<AssetBorrow>()
                    .eq(AssetBorrow::getAssetId, id)
                    .eq(AssetBorrow::getStatus, 0)
                    .orderByDesc(AssetBorrow::getCreateTime)
                    .last("LIMIT 1"));
            if (borrow != null) {
                borrow.setActualReturnTime(LocalDateTime.now());
                borrow.setStatus(1); // 已归还
                borrow.setRemark((borrow.getRemark() != null ? borrow.getRemark() + " | " : "") + "管理员修改资产状态，自动归还");
                borrowMapper.updateById(borrow);
                log.info("资产状态变更，自动归还借用记录: {}", borrow.getBorrowNo());
            }
        }

        // 如果资产原来是维修中状态(4)，现在改成其他状态，需要同步更新维护记录
        if (oldStatus == 4 && newStatus != null && newStatus != 4) {
            // 找到该资产未完成的维护记录，标记为已完成
            AssetMaintenance maintenance = maintenanceMapper.selectOne(new LambdaQueryWrapper<AssetMaintenance>()
                    .eq(AssetMaintenance::getAssetId, id)
                    .eq(AssetMaintenance::getStatus, 0)
                    .orderByDesc(AssetMaintenance::getCreateTime)
                    .last("LIMIT 1"));
            if (maintenance != null) {
                maintenance.setCompleteTime(LocalDateTime.now());
                maintenance.setStatus(1); // 已完成
                maintenanceMapper.updateById(maintenance);
                log.info("资产状态变更，自动完成维护记录: 资产{}", asset.getAssetCode());
            }
        }
        asset.setPurchaseDate(dto.getPurchaseDate());

        assetMapper.updateById(asset);
        log.info("更新资产: {}", asset.getAssetCode());
    }

    @Transactional
    public void deleteAsset(Long id) {
        Asset asset = assetMapper.selectById(id);
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        if (asset.getStatus() == 3) {
            throw new BusinessException("资产已借出，不能删除");
        }
        assetMapper.deleteById(id);
        log.info("删除资产: {}", asset.getAssetCode());
    }

    public List<AssetCategory> getCategories() {
        return categoryMapper.selectList(new LambdaQueryWrapper<AssetCategory>()
                .eq(AssetCategory::getStatus, 1)
                .orderByAsc(AssetCategory::getSortOrder));
    }

    public PageResult<AssetBorrow> getBorrows(int page, int size, Long userId, Long assetId, 
                                               Integer status, String keyword) {
        IPage<AssetBorrow> pageParam = new Page<>(page, size);
        IPage<AssetBorrow> result = borrowMapper.selectBorrowPage(pageParam, userId, assetId, status, keyword);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    public AssetBorrow getBorrowById(Long id) {
        AssetBorrow borrow = borrowMapper.selectBorrowById(id);
        if (borrow == null) {
            throw new BusinessException("借用记录不存在");
        }
        return borrow;
    }

    @Transactional
    public void createBorrow(AssetBorrowDTO dto) {
        Asset asset = assetMapper.selectById(dto.getAssetId());
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        if (asset.getStatus() != 1) {
            throw new BusinessException("资产不可借用");
        }

        AssetBorrow borrow = new AssetBorrow();
        borrow.setBorrowNo("AB" + IdUtil.getSnowflakeNextIdStr());
        borrow.setAssetId(dto.getAssetId());
        borrow.setUserId(SecurityUtils.getCurrentUserId());
        borrow.setBorrowTime(LocalDateTime.now());
        borrow.setExpectedReturnTime(dto.getExpectedReturnTime());
        borrow.setRemark(dto.getRemark());
        borrow.setStatus(0);

        borrowMapper.insert(borrow);

        // 更新资产状态为借出
        asset.setStatus(3);
        assetMapper.updateById(asset);

        log.info("创建资产借用: {}, 资产: {}", borrow.getBorrowNo(), asset.getAssetCode());
    }

    @Transactional
    public void returnAsset(Long borrowId) {
        AssetBorrow borrow = borrowMapper.selectById(borrowId);
        if (borrow == null) {
            throw new BusinessException("借用记录不存在");
        }
        if (borrow.getStatus() != 0) {
            throw new BusinessException("资产已归还");
        }

        borrow.setActualReturnTime(LocalDateTime.now());
        borrow.setStatus(1);
        borrowMapper.updateById(borrow);

        // 更新资产状态为闲置
        Asset asset = assetMapper.selectById(borrow.getAssetId());
        asset.setStatus(1);
        assetMapper.updateById(asset);

        log.info("归还资产: {}, 资产: {}", borrow.getBorrowNo(), asset.getAssetCode());
    }

    public PageResult<AssetMaintenance> getMaintenances(int page, int size, Long assetId, Integer status) {
        IPage<AssetMaintenance> pageParam = new Page<>(page, size);
        IPage<AssetMaintenance> result = maintenanceMapper.selectMaintenancePage(pageParam, assetId, status);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Transactional
    public void createMaintenance(AssetMaintenance maintenance) {
        Asset asset = assetMapper.selectById(maintenance.getAssetId());
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        
        // 检查资产是否已借出，借出的资产不能进行维护
        if (asset.getStatus() == 3) {
            throw new BusinessException("资产已借出，请先归还后再进行维护");
        }
        
        // 检查资产是否已在维修中
        if (asset.getStatus() == 4) {
            throw new BusinessException("资产已在维修中");
        }

        maintenance.setHandlerId(SecurityUtils.getCurrentUserId());
        maintenance.setMaintenanceTime(LocalDateTime.now());
        maintenance.setStatus(0);
        // 记录维护前的资产状态，用于维护完成后恢复
        maintenance.setPreviousStatus(asset.getStatus());
        maintenanceMapper.insert(maintenance);

        // 更新资产状态为维修中
        asset.setStatus(4);
        assetMapper.updateById(asset);

        log.info("创建资产维护记录: 资产{}", asset.getAssetCode());
    }

    @Transactional
    public void completeMaintenance(Long id) {
        AssetMaintenance maintenance = maintenanceMapper.selectById(id);
        if (maintenance == null) {
            throw new BusinessException("维护记录不存在");
        }
        if (maintenance.getStatus() != 0) {
            throw new BusinessException("维护已完成");
        }

        maintenance.setCompleteTime(LocalDateTime.now());
        maintenance.setStatus(1);
        maintenanceMapper.updateById(maintenance);

        // 更新资产状态：恢复到维护前的状态，如果没有记录则默认为闲置
        Asset asset = assetMapper.selectById(maintenance.getAssetId());
        Integer previousStatus = maintenance.getPreviousStatus();
        if (previousStatus != null && previousStatus != 4) {
            asset.setStatus(previousStatus);
        } else {
            asset.setStatus(1); // 默认恢复为闲置
        }
        assetMapper.updateById(asset);

        log.info("完成资产维护: 资产{}", asset.getAssetCode());
    }

    public List<Map<String, Object>> getStatusDistribution() {
        return assetMapper.selectStatusDistribution();
    }

    public List<Map<String, Object>> getCategoryDistribution() {
        return assetMapper.selectCategoryDistribution();
    }
}
