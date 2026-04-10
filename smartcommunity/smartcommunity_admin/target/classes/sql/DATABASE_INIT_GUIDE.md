# 数据库初始化指南

## 问题描述
房产管理模块的楼栋、单元、房屋管理页面没有显示数据，原因是数据库可能没有初始化测试数据。

## 解决方案

### 方式一：使用MySQL命令行工具

1. **打开MySQL命令行或Navicat等数据库工具**

2. **创建数据库（如果未创建）**
```sql
CREATE DATABASE IF NOT EXISTS smartcommunity DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE smartcommunity;
```

3. **执行表结构初始化脚本**
```sql
-- 进入项目目录
source d:/软金7班/graduate/code/smartcommunity/smartcommunity_admin/src/main/resources/sql/init_tables.sql;

-- 或者使用完整路径（Windows）
\. d:/软金7班/graduate/code/smartcommunity/smartcommunity_admin/src/main/resources/sql/init_tables.sql
```

4. **执行测试数据初始化脚本**
```sql
source d:/软金7班/graduate/code/smartcommunity/smartcommunity_admin/src/main/resources/sql/insert_data.sql;
```

5. **执行房屋租买模块测试数据（可选）**
```sql
source d:/软金7班/graduate/code/smartcommunity/smartcommunity_admin/src/main/resources/sql/upgrade_house_rental_data.sql;
```

### 方式二：使用Navicat图形化工具

1. 打开Navicat，连接到MySQL数据库
2. 右键点击 `smartcommunity` 数据库
3. 选择"运行SQL文件"
4. 依次执行以下文件：
   - `init_tables.sql` - 创建表结构
   - `insert_data.sql` - 插入测试数据
   - `upgrade_house_rental_data.sql` - 房屋租买测试数据（可选）

### 方式三：使用项目中的SQL脚本

直接在MySQL中复制粘贴执行以下文件的内容：

1. `smartcommunity_admin/src/main/resources/sql/init_tables.sql`
2. `smartcommunity_admin/src/main/resources/sql/insert_data.sql`
3. `smartcommunity_admin/src/main/resources/sql/upgrade_house_rental_data.sql`（可选）

## 验证数据是否初始化成功

执行以下SQL查询，检查数据是否已插入：

```sql
-- 检查社区数据
SELECT COUNT(*) AS community_count FROM community;
-- 预期结果: 3

-- 检查楼栋数据
SELECT COUNT(*) AS building_count FROM building;
-- 预期结果: 8

-- 检查单元数据
SELECT COUNT(*) AS unit_count FROM unit;
-- 预期结果: 6

-- 检查房屋数据
SELECT COUNT(*) AS house_count FROM house;
-- 预期结果: 12（基础数据）+ 8（租买测试数据，如果执行了upgrade_house_rental_data.sql）

-- 查看楼栋列表（应该包含关联的社区名称）
SELECT b.id, b.building_no, b.building_name, c.name AS community_name, b.total_floors, b.status
FROM building b
LEFT JOIN community c ON b.community_id = c.id
ORDER BY b.id;

-- 查看单元列表（应该包含关联的楼栋和社区名称）
SELECT u.id, u.unit_no, u.unit_name, b.building_name, c.name AS community_name, u.total_floors, u.status
FROM unit u
LEFT JOIN building b ON u.building_id = b.id
LEFT JOIN community c ON b.community_id = c.id
ORDER BY u.id;

-- 查看房屋列表（应该包含关联的楼栋、单元和社区名称）
SELECT h.id, h.house_no, h.floor, b.building_name, u.unit_name, c.name AS community_name, 
       h.house_type, h.area_size, h.status, h.rent_price, h.sale_price
FROM house h
LEFT JOIN building b ON h.building_id = b.id
LEFT JOIN unit u ON h.unit_id = u.id
LEFT JOIN community c ON h.community_id = c.id
ORDER BY h.id
LIMIT 20;
```

## 测试后端API

使用Postman或浏览器测试以下接口：

### 楼栋管理接口
```
GET http://localhost:8081/api/building/list?pageNum=1&pageSize=10
```

预期响应：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 8,
    "list": [
      {
        "id": 1,
        "communityId": 1,
        "buildingNo": "A1",
        "buildingName": "1号楼",
        "communityName": "阳光花园社区",
        "totalFloors": 18,
        "totalUnits": 3,
        "totalHouseholds": 72,
        "status": 1
      },
      ...
    ]
  }
}
```

### 单元管理接口
```
GET http://localhost:8081/api/unit/list?pageNum=1&pageSize=10
```

预期响应：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 6,
    "list": [
      {
        "id": 1,
        "buildingId": 1,
        "unitNo": "1单元",
        "unitName": "1单元",
        "buildingName": "1号楼",
        "communityName": "阳光花园社区",
        "totalFloors": 18,
        "status": 1
      },
      ...
    ]
  }
}
```

### 房屋管理接口
```
GET http://localhost:8081/api/house/list?pageNum=1&pageSize=10
```

预期响应：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 12,
    "list": [
      {
        "id": 1,
        "houseNo": "1-101",
        "floor": 1,
        "buildingName": "1号楼",
        "unitName": "1单元",
        "communityName": "阳光花园社区",
        "houseType": "3室2厅",
        "areaSize": 120.50,
        "status": 1
      },
      ...
    ]
  }
}
```

## 常见问题

### Q1: 执行SQL脚本时报错"表已存在"
**A**: 先删除数据库重新创建，或者手动删除相关表：
```sql
DROP DATABASE IF EXISTS smartcommunity;
CREATE DATABASE smartcommunity DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE smartcommunity;
```

### Q2: 前端仍然无法显示数据
**A**: 
1. 检查后端服务是否正常启动（端口8081）
2. 检查浏览器控制台是否有跨域错误
3. 检查后端日志是否有报错
4. 使用Postman直接测试后端API接口

### Q3: 数据库连接失败
**A**: 
1. 确认MySQL服务已启动
2. 检查 `application.yml` 中的数据库连接配置
3. 确认用户名密码是否正确（默认：root/123456）

## 数据说明

### 房屋状态（status字段）
- 0: 空闲（可租可买）
- 1: 自住
- 2: 已售
- 3: 已租

### 楼栋类型（building_type字段）
- 1: 住宅楼
- 2: 商业楼
- 3: 办公楼

### 装修情况（decoration字段）
- 1: 毛坯
- 2: 简装
- 3: 精装
- 4: 豪装

### 物业类型（property_type字段）
- 1: 住宅
- 2: 商铺
- 3: 办公