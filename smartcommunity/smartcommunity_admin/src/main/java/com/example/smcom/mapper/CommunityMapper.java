package com.example.smcom.mapper;

import com.example.smcom.pojo.Community;
import java.util.List;

public interface CommunityMapper {
    int insertSelective(Community record);
    int updateByPrimaryKeySelective(Community record);
    int deleteByPrimaryKey(Long id);
    Community selectByPrimaryKey(Long id);
    Community selectByCode(String code);
    List<Community> selectByStatus(Integer status);
    List<Community> selectAll();
}
