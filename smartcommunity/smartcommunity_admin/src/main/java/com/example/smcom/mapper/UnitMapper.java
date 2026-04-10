package com.example.smcom.mapper;

import com.example.smcom.pojo.Unit;
import java.util.List;

public interface UnitMapper {
    int insertSelective(Unit record);
    int updateByPrimaryKeySelective(Unit record);
    int deleteByPrimaryKey(Long id);
    Unit selectByPrimaryKey(Long id);
    List<Unit> selectByBuildingId(Long buildingId);
    List<Unit> selectAll();
}
