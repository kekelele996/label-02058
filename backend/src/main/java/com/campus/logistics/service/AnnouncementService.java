package com.campus.logistics.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.logistics.common.BusinessException;
import com.campus.logistics.common.PageResult;
import com.campus.logistics.dto.AnnouncementDTO;
import com.campus.logistics.entity.Announcement;
import com.campus.logistics.mapper.AnnouncementMapper;
import com.campus.logistics.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnnouncementService {

    private final AnnouncementMapper announcementMapper;

    public PageResult<Announcement> getAnnouncements(int page, int size, Integer type, 
                                                      Integer status, String keyword) {
        IPage<Announcement> pageParam = new Page<>(page, size);
        IPage<Announcement> result = announcementMapper.selectAnnouncementPage(pageParam, type, status, keyword);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    public Announcement getAnnouncementById(Long id) {
        Announcement announcement = announcementMapper.selectAnnouncementById(id);
        if (announcement == null) {
            throw new BusinessException("公告不存在");
        }
        return announcement;
    }

    @Transactional
    public void createAnnouncement(AnnouncementDTO dto) {
        Announcement announcement = new Announcement();
        announcement.setTitle(dto.getTitle());
        announcement.setContent(dto.getContent());
        announcement.setType(dto.getType() != null ? dto.getType() : 1);
        announcement.setPublisherId(SecurityUtils.getCurrentUserId());
        announcement.setIsTop(dto.getIsTop() != null ? dto.getIsTop() : 0);
        
        // 支持立即发布
        if (Boolean.TRUE.equals(dto.getPublishNow())) {
            announcement.setStatus(1);
            announcement.setPublishTime(LocalDateTime.now());
        } else {
            announcement.setStatus(0);
        }

        announcementMapper.insert(announcement);
        log.info("创建公告: {}", announcement.getTitle());
    }

    @Transactional
    public void updateAnnouncement(Long id, AnnouncementDTO dto) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            throw new BusinessException("公告不存在");
        }

        announcement.setTitle(dto.getTitle());
        announcement.setContent(dto.getContent());
        if (dto.getType() != null) {
            announcement.setType(dto.getType());
        }
        if (dto.getIsTop() != null) {
            announcement.setIsTop(dto.getIsTop());
        }

        announcementMapper.updateById(announcement);
        log.info("更新公告: {}", announcement.getTitle());
    }

    @Transactional
    public void deleteAnnouncement(Long id) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            throw new BusinessException("公告不存在");
        }
        announcementMapper.deleteById(id);
        log.info("删除公告: {}", announcement.getTitle());
    }

    @Transactional
    public void publishAnnouncement(Long id, boolean publish) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            throw new BusinessException("公告不存在");
        }

        announcement.setStatus(publish ? 1 : 2);
        if (publish) {
            announcement.setPublishTime(LocalDateTime.now());
        }
        announcementMapper.updateById(announcement);
        log.info("{}公告: {}", publish ? "发布" : "下架", announcement.getTitle());
    }

    @Transactional
    public void toggleTop(Long id) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            throw new BusinessException("公告不存在");
        }

        announcement.setIsTop(announcement.getIsTop() == 1 ? 0 : 1);
        announcementMapper.updateById(announcement);
        log.info("{}公告: {}", announcement.getIsTop() == 1 ? "置顶" : "取消置顶", announcement.getTitle());
    }
}
