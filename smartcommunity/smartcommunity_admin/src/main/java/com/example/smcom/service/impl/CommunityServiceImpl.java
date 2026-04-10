package com.example.smcom.service.impl;

import com.example.smcom.exception.BusinessException;
import com.example.smcom.mapper.CommunityMapper;
import com.example.smcom.pojo.Community;
import com.example.smcom.service.CommunityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommunityServiceImpl implements CommunityService {

    @Autowired
    private CommunityMapper communityMapper;

    @Override
    @Transactional
    public Community create(Community community) {
        Community exist = communityMapper.selectByCode(community.getCode());
        if (exist != null) {
            throw new BusinessException(400, "社区编码已存在");
        }
        communityMapper.insertSelective(community);
        return community;
    }

    @Override
    public Community getById(Long id) {
        return communityMapper.selectByPrimaryKey(id);
    }

    @Override
    public Community getByCode(String code) {
        return communityMapper.selectByCode(code);
    }

    @Override
    public List<Community> getByStatus(Integer status) {
        return communityMapper.selectByStatus(status);
    }

    @Override
    public List<Community> getAll() {
        return communityMapper.selectAll();
    }

    @Override
    @Transactional
    public void update(Community community) {
        communityMapper.updateByPrimaryKeySelective(community);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status) {
        Community community = getById(id);
        if (community == null) {
            throw new BusinessException(404, "社区不存在");
        }
        community.setStatus(status);
        communityMapper.updateByPrimaryKeySelective(community);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        communityMapper.deleteByPrimaryKey(id);
    }
}
