package com.example.smcom.mapper;

import com.example.smcom.pojo.Notice;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface NoticeMapper {
    int insertSelective(Notice record);
    int updateByPrimaryKeySelective(Notice record);
    int deleteByPrimaryKey(Long id);
    Notice selectByPrimaryKey(Long id);
    List<Notice> selectByStatus(Integer status);
    List<Notice> selectByStatusAndType(@Param("status") Integer status, @Param("noticeType") Integer noticeType);
    List<Notice> selectAll();
    int incrementReadCount(Long id);
    int countByStatus(@Param("status") Integer status);
}
