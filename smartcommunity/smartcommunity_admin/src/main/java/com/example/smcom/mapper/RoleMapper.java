package com.example.smcom.mapper;

import com.example.smcom.pojo.Role;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色Mapper
 */
public interface RoleMapper {

    int deleteByPrimaryKey(Long id);

    int insert(Role record);

    int insertSelective(Role record);

    Role selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(Role record);

    int updateByPrimaryKey(Role record);

    /**
     * 查询所有角色
     */
    List<Role> selectAll();

    /**
     * 根据状态查询角色
     */
    List<Role> selectByStatus(@Param("status") Integer status);

    /**
     * 根据角色名称查询
     */
    Role selectByRoleName(@Param("roleName") String roleName);
}
