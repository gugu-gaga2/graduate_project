# 周边服务模块API文档

## 模块概述

周边服务模块为用户端提供社区周边商家服务查询功能，支持：
- 基于位置的附近服务搜索
- 按分类筛选服务
- 关键词搜索
- 距离计算和排序
- 服务详情展示

## API接口列表

### 1. 获取服务分类列表

**接口路径**: `GET /api/nearby/categories`

**请求参数**: 无

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "餐饮美食",
      "code": "FOOD",
      "icon": "🍽️",
      "sortOrder": 1,
      "description": "各类餐厅、小吃、饮品店",
      "status": 1
    },
    {
      "id": 2,
      "name": "生活服务",
      "code": "LIFE",
      "icon": "🏪",
      "sortOrder": 2,
      "description": "便利店、洗衣店、维修服务等",
      "status": 1
    }
  ]
}
```

---

### 2. 获取周边服务列表（核心接口）

**接口路径**: `GET /api/nearby/services`

**请求参数**:

| 参数名 | 类型 | 必填 | 默认值 | 说明 |
|--------|------|------|--------|------|
| longitude | BigDecimal | 是 | - | 用户当前经度 |
| latitude | BigDecimal | 是 | - | 用户当前纬度 |
| radius | Integer | 否 | 5000 | 搜索半径（米），默认5公里 |
| categoryId | Long | 否 | - | 服务分类ID |
| keyword | String | 否 | - | 搜索关键词 |
| pageNum | Integer | 否 | 1 | 页码 |
| pageSize | Integer | 否 | 20 | 每页数量 |

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 15,
    "list": [
      {
        "id": 1,
        "name": "老北京炸酱面馆",
        "categoryId": 1,
        "categoryName": "餐饮美食",
        "contactPerson": "张老板",
        "contactPhone": "13800001001",
        "address": "阳光花园小区底商A102",
        "longitude": 116.482345,
        "latitude": 39.912345,
        "businessHours": "08:00-21:00",
        "description": "正宗老北京炸酱面，传承百年工艺...",
        "images": "[\"https://example.com/img/merchant1-1.jpg\"]",
        "logo": "https://example.com/logo/zhajiang.png",
        "rating": 4.8,
        "status": 1,
        "distance": 150.5,
        "distanceText": "151米"
      }
    ],
    "pageNum": 1,
    "pageSize": 20,
    "radius": 5000
  }
}
```

**说明**:
- 返回结果按距离从近到远排序
- `distance` 字段为距离（米）
- `distanceText` 为格式化的距离文本

---

### 3. 获取服务详情

**接口路径**: `GET /api/nearby/services/{id}`

**路径参数**:
- `id`: 服务ID

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| longitude | BigDecimal | 否 | 用户当前经度（用于计算距离） |
| latitude | BigDecimal | 否 | 用户当前纬度（用于计算距离） |

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "老北京炸酱面馆",
    "categoryId": 1,
    "categoryName": "餐饮美食",
    "contactPerson": "张老板",
    "contactPhone": "13800001001",
    "address": "阳光花园小区底商A102",
    "longitude": 116.482345,
    "latitude": 39.912345,
    "businessHours": "08:00-21:00",
    "description": "正宗老北京炸酱面，传承百年工艺，味道地道，分量足，价格实惠。",
    "images": "[\"https://example.com/img/merchant1-1.jpg\",\"https://example.com/img/merchant1-2.jpg\"]",
    "logo": "https://example.com/logo/zhajiang.png",
    "rating": 4.8,
    "status": 1,
    "distance": 150.5,
    "distanceText": "151米"
  }
}
```

---

### 4. 搜索服务

**接口路径**: `GET /api/nearby/search`

**请求参数**:

| 参数名 | 类型 | 必填 | 默认值 | 说明 |
|--------|------|------|--------|------|
| keyword | String | 是 | - | 搜索关键词 |
| longitude | BigDecimal | 否 | - | 用户当前经度 |
| latitude | BigDecimal | 否 | - | 用户当前纬度 |
| pageNum | Integer | 否 | 1 | 页码 |
| pageSize | Integer | 否 | 20 | 每页数量 |

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 5,
    "list": [...],
    "keyword": "炸酱面"
  }
}
```

**说明**:
- 如果提供了位置信息，结果按距离排序
- 否则按评分排序

---

### 5. 获取推荐服务

**接口路径**: `GET /api/nearby/recommend`

**请求参数**:

| 参数名 | 类型 | 必填 | 默认值 | 说明 |
|--------|------|------|--------|------|
| longitude | BigDecimal | 否 | - | 用户当前经度 |
| latitude | BigDecimal | 否 | - | 用户当前纬度 |
| limit | Integer | 否 | 10 | 返回数量 |

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 2,
      "name": "川味轩火锅",
      "rating": 4.9,
      "distance": 280.3,
      "distanceText": "280米"
    }
  ]
}
```

**说明**:
- 按评分从高到低排序
- 如果提供了位置，会计算距离

---

### 6. 获取服务统计

**接口路径**: `GET /api/nearby/statistics`

**请求参数**:

| 参数名 | 类型 | 必填 | 默认值 | 说明 |
|--------|------|------|--------|------|
| longitude | BigDecimal | 是 | - | 用户当前经度 |
| latitude | BigDecimal | 是 | - | 用户当前纬度 |
| radius | Integer | 否 | 5000 | 搜索半径（米） |

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "totalServices": 25,
    "categoryStats": {
      "餐饮美食": 8,
      "生活服务": 5,
      "医疗健康": 3,
      "教育培训": 4,
      "休闲娱乐": 3,
      "美容美发": 2
    },
    "radius": 5000
  }
}
```

---

## 前端集成示例

### Vue.js 示例

```javascript
// 1. 获取周边服务列表
async function getNearbyServices(longitude, latitude, categoryId) {
  const response = await axios.get('/api/nearby/services', {
    params: {
      longitude,
      latitude,
      radius: 5000, // 5公里
      categoryId,
      pageNum: 1,
      pageSize: 20
    }
  });
  return response.data.data;
}

// 2. 获取服务详情
async function getServiceDetail(id, longitude, latitude) {
  const response = await axios.get(`/api/nearby/services/${id}`, {
    params: { longitude, latitude }
  });
  return response.data.data;
}

// 3. 搜索服务
async function searchServices(keyword, longitude, latitude) {
  const response = await axios.get('/api/nearby/search', {
    params: {
      keyword,
      longitude,
      latitude,
      pageNum: 1,
      pageSize: 20
    }
  });
  return response.data.data;
}

// 4. 获取服务分类
async function getCategories() {
  const response = await axios.get('/api/nearby/categories');
  return response.data.data;
}

// 5. 获取推荐服务
async function getRecommendedServices(longitude, latitude) {
  const response = await axios.get('/api/nearby/recommend', {
    params: {
      longitude,
      latitude,
      limit: 10
    }
  });
  return response.data.data;
}

// 6. 获取服务统计
async function getServiceStatistics(longitude, latitude) {
  const response = await axios.get('/api/nearby/statistics', {
    params: {
      longitude,
      latitude,
      radius: 5000
    }
  });
  return response.data.data;
}
```

### 微信小程序示例

```javascript
// 获取当前位置
wx.getLocation({
  type: 'gcj02',
  success: (res) => {
    const longitude = res.longitude;
    const latitude = res.latitude;
    
    // 获取周边服务
    wx.request({
      url: 'http://localhost:8081/api/nearby/services',
      data: {
        longitude,
        latitude,
        radius: 5000
      },
      success: (response) => {
        console.log(response.data.data.list);
      }
    });
  }
});
```

---

## 数据库表结构

### service_category 表（服务分类）
```sql
CREATE TABLE `service_category` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `code` VARCHAR(20) COMMENT '分类编码',
  `icon` VARCHAR(100) COMMENT '图标',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `description` VARCHAR(200) COMMENT '描述',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

### merchant 表（商家信息）
```sql
CREATE TABLE `merchant` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL COMMENT '商家名称',
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `contact_person` VARCHAR(50) COMMENT '联系人',
  `contact_phone` VARCHAR(20) COMMENT '联系电话',
  `address` VARCHAR(200) COMMENT '地址',
  `longitude` DECIMAL(10,6) COMMENT '经度',
  `latitude` DECIMAL(10,6) COMMENT '纬度',
  `business_hours` VARCHAR(50) COMMENT '营业时间',
  `description` TEXT COMMENT '商家描述',
  `images` TEXT COMMENT '图片（JSON数组）',
  `logo` VARCHAR(200) COMMENT 'Logo图片',
  `rating` DECIMAL(2,1) DEFAULT 5.0 COMMENT '评分',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY `idx_category` (`category_id`),
  KEY `idx_status` (`status`),
  KEY `idx_location` (`longitude`, `latitude`)
);
```

---

## 距离计算算法

使用 **Haversine 公式** 计算两点之间的球面距离：

```
a = sin²(Δlat/2) + cos(lat1) × cos(lat2) × sin²(Δlon/2)
c = 2 × atan2(√a, √(1−a))
d = R × c
```

其中：
- R = 6371000米（地球平均半径）
- 结果单位：米

---

## 使用流程

### 1. 初始化数据
```bash
# 执行SQL脚本
source nearby_service_data.sql;
```

### 2. 前端调用流程
1. 获取用户位置（使用浏览器Geolocation API或微信定位）
2. 调用 `/api/nearby/categories` 获取分类列表
3. 调用 `/api/nearby/services` 获取周边服务列表
4. 点击服务查看详情，调用 `/api/nearby/services/{id}`

### 3. 筛选功能
- 按分类筛选：传递 `categoryId` 参数
- 按距离筛选：调整 `radius` 参数
- 按关键词搜索：使用 `/api/nearby/search` 接口

---

## 注意事项

1. **位置精度**: 经纬度保留6位小数，精度约0.1米
2. **距离单位**: 所有距离单位为米
3. **搜索半径**: 建议不超过10公里，避免性能问题
4. **缓存优化**: 可对分类列表进行缓存，减少数据库查询
5. **性能优化**: 数据量大时建议使用空间索引或专业地理数据库