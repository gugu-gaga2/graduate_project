package com.example.smcom.service.impl;

import com.example.smcom.exception.BusinessException;
import com.example.smcom.mapper.BuildingMapper;
import com.example.smcom.mapper.CommunityMapper;
import com.example.smcom.pojo.Building;
import com.example.smcom.pojo.Community;
import com.example.smcom.service.BuildingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BuildingServiceImpl implements BuildingService {

    @Autowired
    private BuildingMapper buildingMapper;

    @Autowired
    private CommunityMapper communityMapper;

    @Override
    @Transactional
    public Building create(Building building) {
        // 检查同一社区下楼栋编号是否重复
        if (building.getCommunityId() != null && building.getBuildingNo() != null) {
            Building exist = buildingMapper.selectByCommunityIdAndNo(building.getCommunityId(), building.getBuildingNo());
            if (exist != null) {
                throw new BusinessException(400, "该社区下已存在编号为 " + building.getBuildingNo() + " 的楼栋");
            }
        }

        // 自动计算总户数
        if (building.getTotalFloors() != null && building.getTotalUnits() != null
                && building.getHouseholdsPerFloor() != null) {
            building.setTotalHouseholds(
                building.getTotalFloors() * building.getTotalUnits() * building.getHouseholdsPerFloor()
            );
        }
        buildingMapper.insertSelective(building);

        // 同步更新社区统计
        if (building.getCommunityId() != null) {
            updateCommunityStats(building.getCommunityId());
        }
        return building;
    }

    @Override
    public Building getById(Long id) {
        return buildingMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<Building> getByCommunityId(Long communityId) {
        return buildingMapper.selectByCommunityId(communityId);
    }

    @Override
    public List<Building> getAll() {
        return buildingMapper.selectAll();
    }

    @Override
    @Transactional
    public void update(Building building) {
        // 检查同一社区下楼栋编号是否重复（排除自身）
        if (building.getCommunityId() != null && building.getBuildingNo() != null) {
            Building exist = buildingMapper.selectByCommunityIdAndNo(building.getCommunityId(), building.getBuildingNo());
            if (exist != null && !exist.getId().equals(building.getId())) {
                throw new BusinessException(400, "该社区下已存在编号为 " + building.getBuildingNo() + " 的楼栋");
            }
        }

        // 自动计算总户数
        if (building.getTotalFloors() != null && building.getTotalUnits() != null
                && building.getHouseholdsPerFloor() != null) {
            building.setTotalHouseholds(
                building.getTotalFloors() * building.getTotalUnits() * building.getHouseholdsPerFloor()
            );
        }
        buildingMapper.updateByPrimaryKeySelective(building);

        // 同步更新社区统计
        if (building.getCommunityId() != null) {
            updateCommunityStats(building.getCommunityId());
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Building building = buildingMapper.selectByPrimaryKey(id);
        if (building == null) {
            throw new BusinessException(404, "楼栋不存在");
        }
        Long communityId = building.getCommunityId();
        buildingMapper.deleteByPrimaryKey(id);

        // 同步更新社区统计
        if (communityId != null) {
            updateCommunityStats(communityId);
        }
    }

    /**
     * 更新社区的楼栋总数和总户数
     */
    private void updateCommunityStats(Long communityId) {
        List<Building> buildings = buildingMapper.selectByCommunityId(communityId);
        int totalBuildings = buildings.size();
        int totalHouseholds = buildings.stream()
                .mapToInt(b -> b.getTotalHouseholds() != null ? b.getTotalHouseholds() : 0)
                .sum();

        Community community = communityMapper.selectByPrimaryKey(communityId);
        if (community != null) {
            community.setTotalBuildings(totalBuildings);
            community.setTotalHouseholds(totalHouseholds);
            communityMapper.updateByPrimaryKeySelective(community);
        }
    }
}
