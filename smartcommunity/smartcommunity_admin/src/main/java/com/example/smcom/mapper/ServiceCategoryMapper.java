package com.example.smcom.mapper;

import com.example.smcom.pojo.ServiceCategory;
import java.util.List;

public interface ServiceCategoryMapper {
    int insertSelective(ServiceCategory record);
    int updateByPrimaryKeySelective(ServiceCategory record);
    int deleteByPrimaryKey(Long id);
    ServiceCategory selectByPrimaryKey(Long id);
    ServiceCategory selectByCode(String code);
    List<ServiceCategory> selectByStatus(Integer status);
    List<ServiceCategory> selectAll();
}
