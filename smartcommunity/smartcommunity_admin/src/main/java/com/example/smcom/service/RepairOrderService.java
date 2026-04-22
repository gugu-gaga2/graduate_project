package com.example.smcom.service;

import com.example.smcom.pojo.RepairOrder;
import com.example.smcom.pojo.WorkerInfo;

import java.util.List;

public interface RepairOrderService {
    RepairOrder createOrder(RepairOrder order);
    RepairOrder getById(Long id);
    RepairOrder getByOrderNo(String orderNo);
    List<RepairOrder> getByCustomerId(Long customerId);
    List<RepairOrder> getByStatus(Integer status);
    List<RepairOrder> getAll();
    void updateOrder(RepairOrder order);
    void updateStatus(Long id, Integer status);
    void assignOrder(Long id, Long assigneeId, String assigneeName);
    void completeOrder(Long id, String repairResult);
    void cancelOrder(Long id);
    void deleteOrder(Long id);
    int countByStatus(Integer status);

    /**
     * 获取物业人员被指派的工作列表（处理中）
     * @param customerId 客户ID（工作人员的customer_id）
     */
    List<RepairOrder> getByAssigneeId(Long customerId);
}
