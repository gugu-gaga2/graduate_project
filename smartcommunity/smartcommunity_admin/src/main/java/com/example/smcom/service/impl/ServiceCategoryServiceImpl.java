package com.example.smcom.service.impl;

import com.example.smcom.exception.BusinessException;
import com.example.smcom.mapper.ServiceCategoryMapper;
import com.example.smcom.pojo.ServiceCategory;
import com.example.smcom.service.ServiceCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServiceCategoryServiceImpl implements ServiceCategoryService {

    @Autowired
    private ServiceCategoryMapper serviceCategoryMapper;

    @Override
    @Transactional
    public ServiceCategory create(ServiceCategory category) {
        if (category.getCode() != null) {
            ServiceCategory exist = serviceCategoryMapper.selectByCode(category.getCode());
            if (exist != null) {
                throw new BusinessException(400, "分类编码已存在");
            }
        }
        serviceCategoryMapper.insertSelective(category);
        return category;
    }

    @Override
    public ServiceCategory getById(Long id) {
        return serviceCategoryMapper.selectByPrimaryKey(id);
    }

    @Override
    public ServiceCategory getByCode(String code) {
        return serviceCategoryMapper.selectByCode(code);
    }

    @Override
    public List<ServiceCategory> getByStatus(Integer status) {
        return serviceCategoryMapper.selectByStatus(status);
    }

    @Override
    public List<ServiceCategory> getAll() {
        return serviceCategoryMapper.selectAll();
    }

    @Override
    @Transactional
    public void update(ServiceCategory category) {
        serviceCategoryMapper.updateByPrimaryKeySelective(category);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        serviceCategoryMapper.deleteByPrimaryKey(id);
    }
}
