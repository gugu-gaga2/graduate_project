package com.example.smcom.service;

import com.example.smcom.pojo.Unit;
import java.util.List;

public interface UnitService {
    Unit create(Unit unit);
    Unit getById(Long id);
    List<Unit> getByBuildingId(Long buildingId);
    List<Unit> getAll();
    void update(Unit unit);
    void delete(Long id);
}
