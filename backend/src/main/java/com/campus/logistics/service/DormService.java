package com.campus.logistics.service;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.logistics.common.BusinessException;
import com.campus.logistics.common.PageResult;
import com.campus.logistics.dto.DormApplicationDTO;
import com.campus.logistics.entity.DormApplication;
import com.campus.logistics.entity.DormBuilding;
import com.campus.logistics.entity.DormRoom;
import com.campus.logistics.entity.User;
import com.campus.logistics.mapper.DormApplicationMapper;
import com.campus.logistics.mapper.DormBuildingMapper;
import com.campus.logistics.mapper.DormRoomMapper;
import com.campus.logistics.mapper.UserMapper;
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
public class DormService {

    private final DormBuildingMapper buildingMapper;
    private final DormRoomMapper roomMapper;
    private final DormApplicationMapper applicationMapper;
    private final UserMapper userMapper;

    public List<DormBuilding> getBuildings() {
        return buildingMapper.selectList(new LambdaQueryWrapper<DormBuilding>()
                .eq(DormBuilding::getStatus, 1)
                .orderByAsc(DormBuilding::getBuildingCode));
    }

    public PageResult<DormRoom> getRooms(int page, int size, Integer buildingId, Integer floor, 
                                          Integer status, String keyword) {
        IPage<DormRoom> pageParam = new Page<>(page, size);
        IPage<DormRoom> result = roomMapper.selectRoomPage(pageParam, buildingId, floor, status, keyword);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    public DormRoom getRoomById(Long id) {
        DormRoom room = roomMapper.selectRoomById(id);
        if (room == null) {
            throw new BusinessException("房间不存在");
        }
        return room;
    }

    public List<DormRoom> getAvailableRooms() {
        return roomMapper.selectAvailableRooms();
    }

    @Transactional
    public void createRoom(DormRoom room) {
        // 检查房间号是否重复
        DormRoom existing = roomMapper.selectOne(new LambdaQueryWrapper<DormRoom>()
                .eq(DormRoom::getBuildingId, room.getBuildingId())
                .eq(DormRoom::getRoomNo, room.getRoomNo()));
        if (existing != null) {
            throw new BusinessException("房间号已存在");
        }
        room.setCurrentCount(0);
        // 如果没有设置状态，默认为可用
        if (room.getStatus() == null) {
            room.setStatus(1);
        }
        roomMapper.insert(room);
        log.info("创建宿舍房间: {}", room.getRoomNo());
    }

    @Transactional
    public void updateRoom(Long id, DormRoom room) {
        DormRoom existing = roomMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("房间不存在");
        }
        room.setId(id);
        roomMapper.updateById(room);
        log.info("更新宿舍房间: {}", room.getRoomNo());
    }

    public PageResult<DormApplication> getApplications(int page, int size, Long userId, 
                                                        Integer type, Integer status) {
        IPage<DormApplication> pageParam = new Page<>(page, size);
        IPage<DormApplication> result = applicationMapper.selectApplicationPage(pageParam, userId, type, status);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    public DormApplication getApplicationById(Long id) {
        DormApplication application = applicationMapper.selectApplicationById(id);
        if (application == null) {
            throw new BusinessException("申请不存在");
        }
        return application;
    }

    @Transactional
    public void createApplication(DormApplicationDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        User user = userMapper.selectById(userId);
        
        // 检查是否有待处理的申请
        DormApplication pending = applicationMapper.selectOne(new LambdaQueryWrapper<DormApplication>()
                .eq(DormApplication::getUserId, userId)
                .eq(DormApplication::getStatus, 0));
        if (pending != null) {
            throw new BusinessException("您有待处理的申请，请等待审批");
        }

        DormApplication application = new DormApplication();
        application.setApplicationNo("DA" + IdUtil.getSnowflakeNextIdStr());
        application.setUserId(userId);
        application.setType(dto.getType());
        application.setFromRoomId(user.getDormRoomId());
        application.setReason(dto.getReason());
        application.setStatus(0);

        if (dto.getType() == 0) { // 入住
            if (user.getDormRoomId() != null) {
                throw new BusinessException("您已有住宿信息，无法申请入住");
            }
            if (dto.getToRoomId() == null) {
                throw new BusinessException("请选择目标房间");
            }
            DormRoom toRoom = roomMapper.selectById(dto.getToRoomId());
            if (toRoom == null || toRoom.getStatus() != 1) {
                throw new BusinessException("目标房间不可用");
            }
            if (toRoom.getCurrentCount() >= toRoom.getCapacity()) {
                throw new BusinessException("目标房间已满");
            }
            application.setToRoomId(dto.getToRoomId());
        } else if (dto.getType() == 1) { // 调宿
            if (dto.getToRoomId() == null) {
                throw new BusinessException("请选择目标房间");
            }
            // 检查目标房间是否与当前房间相同
            if (user.getDormRoomId() != null && user.getDormRoomId().equals(dto.getToRoomId())) {
                throw new BusinessException("目标房间不能与当前房间相同");
            }
            DormRoom toRoom = roomMapper.selectById(dto.getToRoomId());
            if (toRoom == null || toRoom.getCurrentCount() >= toRoom.getCapacity()) {
                throw new BusinessException("目标房间不可用或已满");
            }
            application.setToRoomId(dto.getToRoomId());
        }

        applicationMapper.insert(application);
        String typeText = dto.getType() == 0 ? "入住" : (dto.getType() == 1 ? "调宿" : "退宿");
        log.info("创建宿舍申请: {}, 类型: {}", application.getApplicationNo(), typeText);
    }

    @Transactional
    public void approveApplication(Long id, boolean approved, String remark) {
        DormApplication application = applicationMapper.selectById(id);
        if (application == null) {
            throw new BusinessException("申请不存在");
        }
        if (application.getStatus() != 0) {
            throw new BusinessException("申请已处理");
        }
        
        // 拒绝时必须填写理由
        if (!approved && (remark == null || remark.trim().isEmpty())) {
            throw new BusinessException("拒绝申请时必须填写理由");
        }

        application.setStatus(approved ? 1 : 2);
        application.setHandlerId(SecurityUtils.getCurrentUserId());
        application.setHandleRemark(remark);
        application.setHandleTime(LocalDateTime.now());
        applicationMapper.updateById(application);

        if (approved) {
            User user = userMapper.selectById(application.getUserId());
            if (application.getType() == 0) { // 入住
                // 新房间人数+1
                roomMapper.updateCurrentCount(application.getToRoomId(), 1);
                // 更新用户宿舍
                user.setDormRoomId(application.getToRoomId());
                userMapper.updateById(user);
            } else if (application.getType() == 1) { // 调宿
                // 原房间人数-1
                if (application.getFromRoomId() != null) {
                    roomMapper.updateCurrentCount(application.getFromRoomId(), -1);
                }
                // 新房间人数+1
                roomMapper.updateCurrentCount(application.getToRoomId(), 1);
                // 更新用户宿舍
                user.setDormRoomId(application.getToRoomId());
                userMapper.updateById(user);
            } else { // 退宿
                // 原房间人数-1
                if (application.getFromRoomId() != null) {
                    roomMapper.updateCurrentCount(application.getFromRoomId(), -1);
                }
                // 清空用户宿舍 - 使用 UpdateWrapper 来更新 null 值
                userMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<User>()
                        .eq(User::getId, user.getId())
                        .set(User::getDormRoomId, null));
            }
        }

        log.info("审批宿舍申请: {}, 结果: {}", application.getApplicationNo(), approved ? "通过" : "拒绝");
    }

    public DormRoom getMyDormInfo() {
        Long userId = SecurityUtils.getCurrentUserId();
        User user = userMapper.selectById(userId);
        if (user.getDormRoomId() == null) {
            return null;
        }
        return roomMapper.selectRoomById(user.getDormRoomId());
    }

    public Map<String, Object> getOccupancyStats() {
        return roomMapper.selectOccupancyStats();
    }
}
