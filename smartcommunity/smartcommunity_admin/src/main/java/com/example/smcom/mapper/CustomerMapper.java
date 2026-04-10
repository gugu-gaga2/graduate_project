package com.example.smcom.mapper;

import com.example.smcom.pojo.Customer;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 普通用户Mapper
 */
public interface CustomerMapper {

    int deleteByPrimaryKey(Long id);

    int insert(Customer record);

    int insertSelective(Customer record);

    Customer selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(Customer record);

    int updateByPrimaryKey(Customer record);

    /**
     * 根据用户名查询
     */
    Customer selectByUserName(@Param("userName") String userName);

    /**
     * 根据手机号查询
     */
    Customer selectByPhone(@Param("phone") String phone);

    /**
     * 根据邮箱查询
     */
    Customer selectByEmail(@Param("email") String email);

    /**
     * 查询所有用户
     */
    List<Customer> selectAll();

    /**
     * 根据关键字搜索用户
     */
    List<Customer> selectByKeyword(@Param("keyword") String keyword);
}
