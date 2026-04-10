package com.example.smcom.mapper;

import com.example.smcom.pojo.Merchant;
import java.util.List;

public interface MerchantMapper {
    int insertSelective(Merchant record);
    int updateByPrimaryKeySelective(Merchant record);
    int deleteByPrimaryKey(Long id);
    Merchant selectByPrimaryKey(Long id);
    List<Merchant> selectByCategoryId(Long categoryId);
    List<Merchant> selectByStatus(Integer status);
    List<Merchant> selectAll();
    List<Merchant> selectByKeyword(String keyword);
}
