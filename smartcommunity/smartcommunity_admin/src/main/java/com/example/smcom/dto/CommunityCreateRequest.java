package com.example.smcom.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 新增社区请求DTO（包含楼栋信息）
 */
@Data
public class CommunityCreateRequest {
    private String name;
    private String code;
    private String address;
    private BigDecimal totalArea;
    private String developer;
    private String propertyCompany;
    private String contactPhone;
    private String description;
    private Integer status;
    
    /**
     * 楼栋信息列表
     * 例如：E-001（东区1号楼）、N-001（北区1号楼）
     */
    private List<BuildingInfo> buildings;
    
    /**
     * 楼栋信息
     */
    @Data
    public static class BuildingInfo {
        private String buildingNo;      // 楼栋编号，如 "E-001"
        private String buildingName;     // 楼栋名称，如 "东区1号楼"
        private Integer buildingType;    // 楼栋类型：1=住宅, 2=商业, 3=综合
        private Integer totalFloors;     // 总楼层数
        private Integer totalUnits;       // 单元数
        private Integer householdsPerFloor;  // 每层户数
        private Integer buildYear;        // 建造年份
    }
}
