package com.example.smcom.service.impl;

import com.example.smcom.exception.BusinessException;
import com.example.smcom.mapper.BuildingMapper;
import com.example.smcom.mapper.HouseMapper;
import com.example.smcom.pojo.Building;
import com.example.smcom.pojo.House;
import com.example.smcom.service.HouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class HouseServiceImpl implements HouseService {

    @Autowired
    private HouseMapper houseMapper;

    @Autowired
    private BuildingMapper buildingMapper;

    @Override
    @Transactional
    public House create(House house) {
        // 根据 buildingId 自动填充 communityId
        if (house.getBuildingId() != null) {
            Building building = buildingMapper.selectByPrimaryKey(house.getBuildingId());
            if (building != null) {
                house.setCommunityId(building.getCommunityId());
            }
        }
        houseMapper.insertSelective(house);
        return house;
    }

    @Override
    public House getById(Long id) {
        return houseMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<House> getByBuildingId(Long buildingId) {
        return houseMapper.selectByBuildingId(buildingId);
    }

    @Override
    public List<House> getByCommunityId(Long communityId) {
        return houseMapper.selectByCommunityId(communityId);
    }

    @Override
    public List<House> getByOwnerId(Long ownerId) {
        return houseMapper.selectByOwnerId(ownerId);
    }

    @Override
    public List<House> getAll() {
        return houseMapper.selectAll();
    }

    @Override
    public List<House> getAvailable() {
        return houseMapper.selectAvailable();
    }

    @Override
    @Transactional
    public void update(House house) {
        houseMapper.updateByPrimaryKeySelective(house);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        houseMapper.deleteByPrimaryKey(id);
    }

    @Override
    public List<House> getByFilters(House house) {
        return houseMapper.selectByFilters(house);
    }

    @Override
    @Transactional
    public int batchCreateByBuilding(Long buildingId) {
        Building building = buildingMapper.selectByPrimaryKey(buildingId);
        if (building == null) {
            throw new BusinessException(404, "楼栋不存在");
        }

        Integer totalFloors = building.getTotalFloors();
        Integer totalUnits = building.getTotalUnits();
        Integer householdsPerFloor = building.getHouseholdsPerFloor();

        if (totalFloors == null || totalUnits == null || householdsPerFloor == null) {
            throw new BusinessException(400, "楼栋信息不完整，无法生成房屋");
        }

        // 默认朝向数组
        String[] orientations = {"东", "南", "西", "北", "东南", "西南", "东北", "西北"};
        // 默认户型数组
        String[] houseTypes = {"2室1厅", "3室1厅", "3室2厅", "4室2厅"};

        int count = 0;
        // 遍历每个单元
        for (int unit = 1; unit <= totalUnits; unit++) {
            // 遍历每层楼
            for (int floor = 1; floor <= totalFloors; floor++) {
                // 遍历每层的每户
                for (int room = 1; room <= householdsPerFloor; room++) {
                    House house = new House();
                    house.setBuildingId(buildingId);
                    house.setCommunityId(building.getCommunityId());
                    // 房号格式：单元-楼层+门牌号，如 1-2301 表示1单元23层第1户
                    house.setHouseNo(String.format("%d-%02d%02d", unit, floor, room));
                    house.setFloor(floor);
                    house.setStatus(0); // 空闲状态

                    // 设置默认信息
                    house.setRoomCount(room % 2 == 0 ? 3 : 2); // 随机2-3室
                    house.setHallCount(room % 2 == 0 ? 2 : 1); // 部分2厅

                    // 根据房间数设置面积 (2室约90平, 3室约120平, 4室约150平)
                    if (room % 2 == 0) {
                        house.setAreaSize(new BigDecimal("120.00")); // 3室
                        house.setHouseType("3室2厅");
                        house.setRentPrice(new BigDecimal("3000.00")); // 3室月租3000
                        house.setSalePrice(new BigDecimal("1200000.00")); // 3室售价120万
                    } else {
                        house.setAreaSize(new BigDecimal("90.00")); // 2室
                        house.setHouseType("2室1厅");
                        house.setRentPrice(new BigDecimal("2000.00")); // 2室月租2000
                        house.setSalePrice(new BigDecimal("800000.00")); // 2室售价80万
                    }

                    // 随机朝向（基于房间号和楼层做简单分布）
                    int orientIndex = (unit * room + floor) % orientations.length;
                    house.setOrientation(orientations[orientIndex]);

                    // 随机装修 (1-毛坯, 2-简装, 3-精装)
                    int decorIndex = (unit + room * floor) % 3 + 1;
                    house.setDecoration(decorIndex);

                    // 根据楼栋名称决定物业类型
                    int propertyType = 1; // 默认住宅
                    String name = building.getBuildingName() != null ? building.getBuildingName() : "";
                    if (name.contains("商业")) {
                        propertyType = 2; // 商业
                    } else if (name.contains("办公")) {
                        propertyType = 3; // 办公
                    }
                    house.setPropertyType(propertyType);

                    houseMapper.insertSelective(house);
                    count++;
                }
            }
        }
        return count;
    }
}
