package com.example.smcom.service.impl;

import com.example.smcom.mapper.MerchantMapper;
import com.example.smcom.pojo.Merchant;
import com.example.smcom.service.MerchantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MerchantServiceImpl implements MerchantService {

    @Autowired
    private MerchantMapper merchantMapper;

    @Override
    @Transactional
    public Merchant create(Merchant merchant) {
        merchantMapper.insertSelective(merchant);
        return merchant;
    }

    @Override
    public Merchant getById(Long id) {
        return merchantMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<Merchant> getByCategoryId(Long categoryId) {
        return merchantMapper.selectByCategoryId(categoryId);
    }

    @Override
    public List<Merchant> getByStatus(Integer status) {
        return merchantMapper.selectByStatus(status);
    }

    @Override
    public List<Merchant> getAll() {
        return merchantMapper.selectAll();
    }

    @Override
    public List<Merchant> getByKeyword(String keyword) {
        return merchantMapper.selectByKeyword(keyword);
    }

    @Override
    @Transactional
    public void update(Merchant merchant) {
        merchantMapper.updateByPrimaryKeySelective(merchant);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status) {
        Merchant merchant = getById(id);
        if (merchant != null) {
            merchant.setStatus(status);
            merchantMapper.updateByPrimaryKeySelective(merchant);
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        merchantMapper.deleteByPrimaryKey(id);
    }
}
