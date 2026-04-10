package com.example.smcom.service;

import com.example.smcom.pojo.Notice;
import java.util.List;

public interface NoticeService {
    Notice create(Notice notice);
    Notice getById(Long id);
    List<Notice> getByStatus(Integer status);
    List<Notice> getByStatusAndType(Integer status, Integer noticeType);
    List<Notice> getAll();
    void update(Notice notice);
    void publish(Long id, Long adminId, String adminName);
    void withdraw(Long id);
    void delete(Long id);
    void incrementReadCount(Long id);
    int countByStatus(Integer status);
}
