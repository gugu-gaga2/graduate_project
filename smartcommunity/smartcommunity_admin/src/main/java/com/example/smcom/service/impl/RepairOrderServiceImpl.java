package com.example.smcom.service.impl;

import com.example.smcom.exception.BusinessException;
import com.example.smcom.mapper.RepairOrderLogMapper;
import com.example.smcom.mapper.RepairOrderMapper;
import com.example.smcom.mapper.WorkerInfoMapper;
import com.example.smcom.pojo.RepairOrder;
import com.example.smcom.pojo.RepairOrderLog;
import com.example.smcom.pojo.WorkerInfo;
import com.example.smcom.service.RepairOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class RepairOrderServiceImpl implements RepairOrderService {

    @Autowired
    private RepairOrderMapper repairOrderMapper;

    @Autowired
    private RepairOrderLogMapper repairOrderLogMapper;

    @Autowired
    private WorkerInfoMapper workerInfoMapper;

    @Override
    @Transactional
    public RepairOrder createOrder(RepairOrder order) {
        order.setOrderNo("RO" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4));
        order.setStatus(0);
        repairOrderMapper.insertSelective(order);
        // 记录创建日志
        RepairOrderLog log = new RepairOrderLog();
        log.setOrderId(order.getId());
        log.setOperatorId(order.getCustomerId());
        log.setOperatorName(order.getCustomerName());
        log.setOperatorType(1);
        log.setAction("创建工单");
        log.setToStatus(0);
        repairOrderLogMapper.insertSelective(log);
        return order;
    }

    @Override
    public RepairOrder getById(Long id) {
        return repairOrderMapper.selectByPrimaryKey(id);
    }

    @Override
    public RepairOrder getByOrderNo(String orderNo) {
        return repairOrderMapper.selectByOrderNo(orderNo);
    }

    @Override
    public List<RepairOrder> getByCustomerId(Long customerId) {
        return repairOrderMapper.selectByCustomerId(customerId);
    }

    @Override
    public List<RepairOrder> getByStatus(Integer status) {
        return repairOrderMapper.selectByStatus(status);
    }

    @Override
    public List<RepairOrder> getAll() {
        return repairOrderMapper.selectAll();
    }

    @Override
    @Transactional
    public void updateOrder(RepairOrder order) {
        repairOrderMapper.updateByPrimaryKeySelective(order);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status) {
        RepairOrder order = getById(id);
        if (order == null) {
            throw new BusinessException(404, "工单不存在");
        }
        Integer oldStatus = order.getStatus();
        repairOrderMapper.updateStatus(id, status);
        // 记录状态变更日志
        RepairOrderLog log = new RepairOrderLog();
        log.setOrderId(id);
        log.setFromStatus(oldStatus);
        log.setToStatus(status);
        log.setAction("状态变更");
        log.setOperatorType(2);
        repairOrderLogMapper.insertSelective(log);
    }

    @Override
    @Transactional
    public void assignOrder(Long id, Long assigneeId, String assigneeName) {
        RepairOrder order = getById(id);
        if (order == null) {
            throw new BusinessException(404, "工单不存在");
        }
        order.setAssigneeId(assigneeId);
        order.setAssigneeName(assigneeName);
        order.setAssignTime(new Date());
        order.setStatus(1);
        repairOrderMapper.updateByPrimaryKeySelective(order);

        // 更新维修人员的工作状态为忙碌
        workerInfoMapper.updateWorkStatus(assigneeId, 1);

        // 记录指派日志
        RepairOrderLog log = new RepairOrderLog();
        log.setOrderId(id);
        log.setOperatorId(assigneeId);
        log.setOperatorName(assigneeName);
        log.setOperatorType(2);
        log.setAction("指派维修人员");
        log.setFromStatus(0);
        log.setToStatus(1);
        log.setRemark("指派给: " + assigneeName);
        repairOrderLogMapper.insertSelective(log);
    }

    @Override
    @Transactional
    public void completeOrder(Long id, String repairResult) {
        RepairOrder order = getById(id);
        if (order == null) {
            throw new BusinessException(404, "工单不存在");
        }
        order.setRepairResult(repairResult);
        order.setCompleteTime(new Date());
        order.setStatus(2);
        repairOrderMapper.updateByPrimaryKeySelective(order);

        // 更新维修人员的工作状态为空闲
        if (order.getAssigneeId() != null) {
            workerInfoMapper.updateWorkStatus(order.getAssigneeId(), 0);
        }

        // 记录完成日志
        RepairOrderLog log = new RepairOrderLog();
        log.setOrderId(id);
        log.setOperatorType(2);
        log.setAction("维修完成");
        log.setFromStatus(1);
        log.setToStatus(2);
        log.setRemark(repairResult);
        repairOrderLogMapper.insertSelective(log);
    }

    @Override
    @Transactional
    public void cancelOrder(Long id) {
        RepairOrder order = getById(id);
        if (order == null) {
            throw new BusinessException(404, "工单不存在");
        }
        if (order.getStatus() > 1) {
            throw new BusinessException(400, "该工单状态不允许取消");
        }
        Integer oldStatus = order.getStatus();
        order.setStatus(4);
        repairOrderMapper.updateByPrimaryKeySelective(order);
        // 记录取消日志
        RepairOrderLog log = new RepairOrderLog();
        log.setOrderId(id);
        log.setOperatorType(2);
        log.setAction("取消工单");
        log.setFromStatus(oldStatus);
        log.setToStatus(4);
        repairOrderLogMapper.insertSelective(log);
    }

    @Override
    @Transactional
    public void deleteOrder(Long id) {
        repairOrderMapper.deleteByPrimaryKey(id);
    }

    @Override
    public int countByStatus(Integer status) {
        return repairOrderMapper.countByStatus(status);
    }

    @Override
    public List<RepairOrder> getByAssigneeId(Long customerId) {
        return repairOrderMapper.selectByAssigneeId(customerId);
    }
}
