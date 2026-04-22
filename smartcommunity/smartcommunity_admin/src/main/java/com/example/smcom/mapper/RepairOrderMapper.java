package com.example.smcom.mapper;

import com.example.smcom.pojo.RepairOrder;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface RepairOrderMapper {
    int insertSelective(RepairOrder record);
    int updateByPrimaryKeySelective(RepairOrder record);
    int deleteByPrimaryKey(Long id);
    RepairOrder selectByPrimaryKey(Long id);
    RepairOrder selectByOrderNo(String orderNo);
    List<RepairOrder> selectByCustomerId(Long customerId);
    List<RepairOrder> selectByStatus(Integer status);
    List<RepairOrder> selectAll();
    int countByStatus(Integer status);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 根据指派人ID查询（物业人员查看自己被指派的任务）
     */
    List<RepairOrder> selectByAssigneeId(@Param("assigneeId") Long assigneeId);
}
