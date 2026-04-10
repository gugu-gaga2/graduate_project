package com.example.smcom.service.impl;

import com.example.smcom.exception.BusinessException;
import com.example.smcom.mapper.NoticeMapper;
import com.example.smcom.pojo.Notice;
import com.example.smcom.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class NoticeServiceImpl implements NoticeService {

    @Autowired
    private NoticeMapper noticeMapper;

    @Override
    @Transactional
    public Notice create(Notice notice) {
        notice.setStatus(0);
        notice.setReadCount(0);
        noticeMapper.insertSelective(notice);
        return notice;
    }

    @Override
    public Notice getById(Long id) {
        return noticeMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<Notice> getByStatus(Integer status) {
        return noticeMapper.selectByStatus(status);
    }

    @Override
    public List<Notice> getByStatusAndType(Integer status, Integer noticeType) {
        return noticeMapper.selectByStatusAndType(status, noticeType);
    }

    @Override
    public List<Notice> getAll() {
        return noticeMapper.selectAll();
    }

    @Override
    @Transactional
    public void update(Notice notice) {
        noticeMapper.updateByPrimaryKeySelective(notice);
    }

    @Override
    @Transactional
    public void publish(Long id, Long adminId, String adminName) {
        Notice notice = getById(id);
        if (notice == null) {
            throw new BusinessException(404, "公告不存在");
        }
        notice.setStatus(1);
        notice.setPublishTime(new Date());
        notice.setAdminId(adminId);
        notice.setAdminName(adminName);
        noticeMapper.updateByPrimaryKeySelective(notice);
    }

    @Override
    @Transactional
    public void withdraw(Long id) {
        Notice notice = getById(id);
        if (notice == null) {
            throw new BusinessException(404, "公告不存在");
        }
        notice.setStatus(2);
        noticeMapper.updateByPrimaryKeySelective(notice);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        noticeMapper.deleteByPrimaryKey(id);
    }

    @Override
    @Transactional
    public void incrementReadCount(Long id) {
        noticeMapper.incrementReadCount(id);
    }

    @Override
    public int countByStatus(Integer status) {
        return noticeMapper.countByStatus(status);
    }
}
