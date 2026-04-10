package com.example.smcom.mapper;

import com.example.smcom.pojo.NoticeRead;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface NoticeReadMapper {
    int insertSelective(NoticeRead record);
    NoticeRead selectByPrimaryKey(Long id);
    NoticeRead selectByNoticeIdAndCustomerId(@Param("noticeId") Long noticeId, @Param("customerId") Long customerId);
    List<NoticeRead> selectByNoticeId(Long noticeId);
    List<NoticeRead> selectByCustomerId(Long customerId);
}
