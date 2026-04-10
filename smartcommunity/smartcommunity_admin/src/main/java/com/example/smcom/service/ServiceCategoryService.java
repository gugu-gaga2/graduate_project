package com.example.smcom.service;

import com.example.smcom.pojo.ServiceCategory;
import java.util.List;

public interface ServiceCategoryService {
    ServiceCategory create(ServiceCategory category);
    ServiceCategory getById(Long id);
    ServiceCategory getByCode(String code);
    List<ServiceCategory> getByStatus(Integer status);
    List<ServiceCategory> getAll();
    void update(ServiceCategory category);
    void delete(Long id);
}
