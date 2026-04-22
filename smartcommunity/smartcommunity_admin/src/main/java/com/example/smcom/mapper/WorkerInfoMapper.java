package com.example.smcom.mapper;

import com.example.smcom.pojo.WorkerInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 物业人员Mapper
 */
public interface WorkerInfoMapper {

    int deleteByPrimaryKey(Long id);

    int insert(WorkerInfo record);

    int insertSelective(WorkerInfo record);

    WorkerInfo selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(WorkerInfo record);

    int updateByPrimaryKey(WorkerInfo record);

    /**
     * 根据客户ID查询
     */
    WorkerInfo selectByCustomerId(@Param("customerId") Long customerId);

    /**
     * 查询所有物业人员
     */
    List<WorkerInfo> selectAll();

    /**
     * 根据角色ID查询
     */
    List<WorkerInfo> selectByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据状态查询
     */
    List<WorkerInfo> selectByStatus(@Param("status") Integer status);

    /**
     * 根据关键字搜索
     */
    List<WorkerInfo> selectByKeyword(@Param("keyword") String keyword);

    /**
     * 更新工作状态
     */
    int updateWorkStatus(@Param("id") Long id, @Param("workStatus") Integer workStatus);

    /**
     * 增加接单数量
     */
    int incrementOrderCount(@Param("id") Long id);

    /**
     * 根据客户ID更新用户类型
     */
    int updateCustomerUserType(@Param("customerId") Long customerId, @Param("userType") Integer userType);

}
