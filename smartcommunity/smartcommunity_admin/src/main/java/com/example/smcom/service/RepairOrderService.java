package com.example.smcom.service;

import com.example.smcom.pojo.RepairOrder;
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
}
