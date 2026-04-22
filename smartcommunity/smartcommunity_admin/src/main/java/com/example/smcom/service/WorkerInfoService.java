package com.example.smcom.service;

import com.example.smcom.pojo.WorkerInfo;

import java.util.List;

/**
 * 物业人员服务接口
 */
public interface WorkerInfoService {
    /**
     * 获取所有物业人员
     */
    List<WorkerInfo> getAll();

    /**
     * 根据ID获取物业人员
     */
    WorkerInfo getById(Long id);

    /**
     * 根据客户ID获取物业人员
     */
    WorkerInfo getByCustomerId(Long customerId);

    /**
     * 根据关键字搜索
     */
    List<WorkerInfo> search(String keyword);

    /**
     * 根据角色ID获取物业人员
     */
    List<WorkerInfo> getByRoleId(Long roleId);

    /**
     * 根据状态获取物业人员
     */
    List<WorkerInfo> getByStatus(Integer status);

    /**
     * 添加物业人员
     */
    void add(WorkerInfo workerInfo);

    /**
     * 更新物业人员
     */
    void update(WorkerInfo workerInfo);

    /**
     * 删除物业人员
     */
    void delete(Long id);

    /**
     * 更新启用状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 更新工作状态
     */
    void updateWorkStatus(Long id, Integer workStatus);

    /**
     * 增加接单数量
     */
    void incrementOrderCount(Long id);

    /**
     * 申请成为物业人员（status=0 待审核）
     */
    void apply(WorkerInfo workerInfo);

    /**
     * 审核申请（通过/拒绝）
     * @param id 物业人员记录ID
     * @param status 审核状态（1=通过，0=拒绝/禁用）
     */
    void review(Long id, Integer status);

}
