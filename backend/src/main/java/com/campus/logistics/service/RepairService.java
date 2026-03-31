package com.campus.logistics.service;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.logistics.common.BusinessException;
import com.campus.logistics.common.PageResult;
import com.campus.logistics.dto.RepairFeedbackDTO;
import com.campus.logistics.dto.RepairOrderDTO;
import com.campus.logistics.entity.RepairFeedback;
import com.campus.logistics.entity.RepairOrder;
import com.campus.logistics.entity.RepairType;
import com.campus.logistics.mapper.RepairFeedbackMapper;
import com.campus.logistics.mapper.RepairOrderMapper;
import com.campus.logistics.mapper.RepairTypeMapper;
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
public class RepairService {

    private final RepairOrderMapper orderMapper;
    private final RepairTypeMapper typeMapper;
    private final RepairFeedbackMapper feedbackMapper;

    public PageResult<RepairOrder> getOrders(int page, int size, Long userId, Integer status, 
                                              Integer typeId, String keyword) {
        IPage<RepairOrder> pageParam = new Page<>(page, size);
        IPage<RepairOrder> result = orderMapper.selectOrderPage(pageParam, userId, status, typeId, keyword);
        
        // 加载评价信息
        for (RepairOrder order : result.getRecords()) {
            if (order.getStatus() == 2) {
                RepairFeedback feedback = feedbackMapper.selectOne(
                        new LambdaQueryWrapper<RepairFeedback>().eq(RepairFeedback::getOrderId, order.getId()));
                order.setFeedback(feedback);
            }
        }
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    public RepairOrder getOrderById(Long id) {
        RepairOrder order = orderMapper.selectOrderById(id);
        if (order == null) {
            throw new BusinessException("工单不存在");
        }
        if (order.getStatus() == 2) {
            RepairFeedback feedback = feedbackMapper.selectOne(
                    new LambdaQueryWrapper<RepairFeedback>().eq(RepairFeedback::getOrderId, id));
            order.setFeedback(feedback);
        }
        return order;
    }

    @Transactional
    public void createOrder(RepairOrderDTO dto) {
        RepairOrder order = new RepairOrder();
        order.setOrderNo("RO" + IdUtil.getSnowflakeNextIdStr());
        order.setUserId(SecurityUtils.getCurrentUserId());
        order.setRepairTypeId(dto.getRepairTypeId());
        order.setTitle(dto.getTitle());
        order.setDescription(dto.getDescription());
        order.setLocation(dto.getLocation());
        order.setImages(dto.getImages());
        order.setStatus(0);

        orderMapper.insert(order);
        log.info("创建报修工单: {}", order.getOrderNo());
    }

    @Transactional
    public void assignOrder(Long id, Long handlerId) {
        RepairOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("工单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("工单状态不允许分配");
        }

        order.setHandlerId(handlerId);
        order.setStatus(1);
        order.setAssignTime(LocalDateTime.now());
        orderMapper.updateById(order);
        log.info("分配报修工单: {} -> 处理人: {}", order.getOrderNo(), handlerId);
    }

    @Transactional
    public void completeOrder(Long id) {
        RepairOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("工单不存在");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException("工单状态不允许完成");
        }
        
        // 维修人员只能完成分配给自己的工单
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!SecurityUtils.isAdmin() && (order.getHandlerId() == null || !order.getHandlerId().equals(currentUserId))) {
            throw new BusinessException("只能完成分配给自己的工单");
        }

        order.setStatus(2);
        order.setCompleteTime(LocalDateTime.now());
        orderMapper.updateById(order);
        log.info("完成报修工单: {}", order.getOrderNo());
    }

    @Transactional
    public void cancelOrder(Long id) {
        RepairOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("工单不存在");
        }
        Long currentUserId = SecurityUtils.getCurrentUserId();
        // 允许工单创建者、管理员或被分配的维修人员取消
        boolean isOwner = order.getUserId().equals(currentUserId);
        boolean isAssignedHandler = order.getHandlerId() != null && order.getHandlerId().equals(currentUserId);
        if (!isOwner && !SecurityUtils.isAdmin() && !isAssignedHandler) {
            throw new BusinessException("无权取消此工单");
        }
        if (order.getStatus() == 2 || order.getStatus() == 3) {
            throw new BusinessException("工单状态不允许取消");
        }

        order.setStatus(3);
        orderMapper.updateById(order);
        log.info("取消报修工单: {}", order.getOrderNo());
    }

    @Transactional
    public void submitFeedback(Long orderId, RepairFeedbackDTO dto) {
        RepairOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("工单不存在");
        }
        if (order.getStatus() != 2) {
            throw new BusinessException("工单未完成，不能评价");
        }
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!order.getUserId().equals(currentUserId)) {
            throw new BusinessException("只能评价自己的工单");
        }

        // 检查是否已评价
        RepairFeedback existing = feedbackMapper.selectOne(
                new LambdaQueryWrapper<RepairFeedback>().eq(RepairFeedback::getOrderId, orderId));
        if (existing != null) {
            throw new BusinessException("已经评价过了");
        }

        RepairFeedback feedback = new RepairFeedback();
        feedback.setOrderId(orderId);
        feedback.setUserId(currentUserId);
        feedback.setRating(dto.getRating());
        feedback.setContent(dto.getContent());
        feedbackMapper.insert(feedback);
        log.info("提交报修评价: 工单{}, 评分{}", order.getOrderNo(), dto.getRating());
    }

    public List<RepairType> getTypes() {
        return typeMapper.selectList(new LambdaQueryWrapper<RepairType>()
                .eq(RepairType::getStatus, 1)
                .orderByAsc(RepairType::getSortOrder));
    }

    public List<Map<String, Object>> getMonthlyTrend() {
        return orderMapper.selectMonthlyTrend();
    }

    public List<Map<String, Object>> getTypeDistribution() {
        return orderMapper.selectTypeDistribution();
    }

    public List<Map<String, Object>> getRatingDistribution() {
        return feedbackMapper.selectRatingDistribution();
    }

    public Double getAverageRating() {
        return feedbackMapper.selectAverageRating();
    }
}
