package com.example.smcom.service;

import com.example.smcom.pojo.Merchant;
import java.util.List;

public interface MerchantService {
    Merchant create(Merchant merchant);
    Merchant getById(Long id);
    List<Merchant> getByCategoryId(Long categoryId);
    List<Merchant> getByStatus(Integer status);
    List<Merchant> getAll();
    List<Merchant> getByKeyword(String keyword);
    void update(Merchant merchant);
    void updateStatus(Long id, Integer status);
    void delete(Long id);
}
