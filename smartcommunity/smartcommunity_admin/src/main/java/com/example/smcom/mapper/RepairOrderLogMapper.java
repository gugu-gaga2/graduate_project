package com.example.smcom.mapper;

import com.example.smcom.pojo.RepairOrderLog;
import java.util.List;

public interface RepairOrderLogMapper {
    int insertSelective(RepairOrderLog record);
    RepairOrderLog selectByPrimaryKey(Long id);
    List<RepairOrderLog> selectByOrderId(Long orderId);
}
