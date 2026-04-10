package com.example.smcom.mapper;

import com.example.smcom.pojo.Admin;
import org.apache.ibatis.annotations.Param;

/**
* @author 王昌聪
* @description 针对表【admin(管理员表)】的数据库操作Mapper
* @createDate 2026-03-21 20:24:35
* @Entity com.example.smcom.pojo.Admin
*/
public interface AdminMapper {

    int deleteByPrimaryKey(Long id);

    int insert(Admin record);

    int insertSelective(Admin record);

    Admin selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(Admin record);

    int updateByPrimaryKey(Admin record);

    /**
     * 根据用户名查询
     */
    Admin selectByUserName(@Param("userName") String userName);

    /**
     * 根据手机号查询
     */
    Admin selectByPhone(@Param("phone") String phone);

    /**
     * 根据邮箱查询
     */
    Admin selectByEmail(@Param("email") String email);

}
