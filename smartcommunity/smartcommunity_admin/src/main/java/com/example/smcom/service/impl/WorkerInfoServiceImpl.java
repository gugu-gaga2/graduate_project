package com.example.smcom.service.impl;

import com.example.smcom.exception.BusinessException;
import com.example.smcom.mapper.WorkerInfoMapper;
import com.example.smcom.pojo.WorkerInfo;
import com.example.smcom.service.WorkerInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 物业人员服务实现类
 */
@Service
public class WorkerInfoServiceImpl implements WorkerInfoService {

    @Autowired
    private WorkerInfoMapper workerInfoMapper;

    @Override
    public List<WorkerInfo> getAll() {
        return workerInfoMapper.selectAll();
    }

    @Override
    public WorkerInfo getById(Long id) {
        return workerInfoMapper.selectByPrimaryKey(id);
    }

    @Override
    public WorkerInfo getByCustomerId(Long customerId) {
        return workerInfoMapper.selectByCustomerId(customerId);
    }

    @Override
    public List<WorkerInfo> search(String keyword) {
        return workerInfoMapper.selectByKeyword(keyword);
    }

    @Override
    public List<WorkerInfo> getByRoleId(Long roleId) {
        return workerInfoMapper.selectByRoleId(roleId);
    }

    @Override
    public List<WorkerInfo> getByStatus(Integer status) {
        return workerInfoMapper.selectByStatus(status);
    }

    @Override
    @Transactional
    public void add(WorkerInfo workerInfo) {
        // 检查客户是否已经是物业人员
        WorkerInfo existWorker = workerInfoMapper.selectByCustomerId(workerInfo.getCustomerId());
        if (existWorker != null) {
            throw new BusinessException(400, "该用户已经是物业人员");
        }
        workerInfo.setStatus(1);  // 默认启用
        workerInfo.setWorkStatus(0);  // 默认空闲
        workerInfo.setOrderCount(0);  // 初始接单数量为0
        workerInfo.setCreateTime(new Date());
        workerInfoMapper.insertSelective(workerInfo);
    }

    @Override
    @Transactional
    public void update(WorkerInfo workerInfo) {
        WorkerInfo existWorker = workerInfoMapper.selectByPrimaryKey(workerInfo.getId());
        if (existWorker == null) {
            throw new BusinessException(404, "物业人员不存在");
        }
        workerInfoMapper.updateByPrimaryKeySelective(workerInfo);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        WorkerInfo worker = workerInfoMapper.selectByPrimaryKey(id);
        if (worker == null) {
            throw new BusinessException(404, "物业人员不存在");
        }
        workerInfoMapper.deleteByPrimaryKey(id);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status) {
        WorkerInfo worker = workerInfoMapper.selectByPrimaryKey(id);
        if (worker == null) {
            throw new BusinessException(404, "物业人员不存在");
        }
        worker.setStatus(status);
        workerInfoMapper.updateByPrimaryKeySelective(worker);
    }

    @Override
    @Transactional
    public void updateWorkStatus(Long id, Integer workStatus) {
        WorkerInfo worker = workerInfoMapper.selectByPrimaryKey(id);
        if (worker == null) {
            throw new BusinessException(404, "物业人员不存在");
        }
        workerInfoMapper.updateWorkStatus(id, workStatus);
    }

    @Override
    @Transactional
    public void incrementOrderCount(Long id) {
        WorkerInfo worker = workerInfoMapper.selectByPrimaryKey(id);
        if (worker == null) {
            throw new BusinessException(404, "物业人员不存在");
        }
        workerInfoMapper.incrementOrderCount(id);
    }

    @Override
    @Transactional
    public void apply(WorkerInfo workerInfo) {
        // 检查客户是否已经是物业人员或申请中
        WorkerInfo existWorker = workerInfoMapper.selectByCustomerId(workerInfo.getCustomerId());
        if (existWorker != null) {
            if (existWorker.getStatus() == 0) {
                throw new BusinessException(400, "您已提交申请，请等待审核");
            } else {
                throw new BusinessException(400, "您已经是物业人员");
            }
        }
        workerInfo.setStatus(0);  // 待审核状态
        workerInfo.setWorkStatus(0);  // 默认空闲
        workerInfo.setOrderCount(0);  // 初始接单数量为0
        workerInfo.setCreateTime(new Date());
        workerInfoMapper.insertSelective(workerInfo);
    }

    @Override
    @Transactional
    public void review(Long id, Integer status) {
        WorkerInfo worker = workerInfoMapper.selectByPrimaryKey(id);
        if (worker == null) {
            throw new BusinessException(404, "申请记录不存在");
        }
        if (worker.getStatus() != 0) {
            throw new BusinessException(400, "该申请已审核，无法重复操作");
        }

        if (status == 1) {
            // 审核通过：设置为启用状态，并更新用户类型为工作人员(2)
            worker.setStatus(1);
            workerInfoMapper.updateByPrimaryKeySelective(worker);
            // 更新用户类型为工作人员
            workerInfoMapper.updateCustomerUserType(worker.getCustomerId(), 2);
        } else {
            // 审核拒绝或禁用：删除申请记录
            workerInfoMapper.deleteByPrimaryKey(id);
        }
    }

}
