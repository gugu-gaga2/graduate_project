# 智慧社区管理系统 - API接口测试文档

> **版本**: v1.0  
> **基础路径**: `http://localhost:8081`  
> **认证方式**: JWT Token (Header: `Authorization: Bearer {token}`)  
> **更新日期**: 2026-03-25

---

## 目录

- [1. 客户管理模块](#1-客户管理模块)
- [2. 在线报修管理模块](#2-在线报修管理模块)
- [3. 车位信息管理模块](#3-车位信息管理模块)
- [4. 车位租买管理模块](#4-车位租买管理模块)
- [5. 社区信息管理模块](#5-社区信息管理模块)
- [6. 楼栋管理模块](#6-楼栋管理模块)
- [7. 单元管理模块](#7-单元管理模块)
- [8. 房屋管理模块](#8-房屋管理模块)
- [9. 居民档案管理模块](#9-居民档案管理模块)
- [10. 服务分类管理模块](#10-服务分类管理模块)
- [11. 商户管理模块](#11-商户管理模块)
- [12. 问卷调查管理模块](#12-问卷调查管理模块)
- [13. 通知公告管理模块](#13-通知公告管理模块)
- [14. 通用错误码](#14-通用错误码)

---

## 通用响应格式

### 成功响应
```json
{
    "code": 200,
    "message": "操作成功",
    "data": { ... }
}
```

### 失败响应
```json
{
    "code": 400,
    "message": "错误信息描述",
    "data": null
}
```

---

## 1. 客户管理模块

### 1.1 获取客户列表

| 属性 | 值 |
|------|-----|
| **接口名称** | 获取客户列表（分页） |
| **请求方式** | GET |
| **请求URL** | `/api/customer/list` |

#### 请求参数

| 参数名 | 类型 | 必填 | 默认值 | 说明 |
|--------|------|------|--------|------|
| pageNum | Integer | 否 | 1 | 页码 |
| pageSize | Integer | 否 | 10 | 每页条数 |
| status | Integer | 否 | - | 状态筛选：0-禁用，1-启用 |
| keyword | String | 否 | - | 搜索关键字（用户名/姓名/手机号/邮箱） |

#### 响应示例
```json
{
    "code": 200,
    "message": "操作成功",
    "data": {
        "total": 100,
        "list": [
            {
                "id": 1,
                "userName": "zhangsan",
                "realName": "张三",
                "gender": 1,
                "age": 30,
                "phone": "13800138000",
                "email": "zhangsan@example.com",
                "role": "user",
                "status": 1,
                "address": "北京市朝阳区XX小区1号楼101室",
                "payStatus": "正常",
                "houseInfo": "1号楼1单元101室",
                "houseProperty": "京房权证朝字第20150001号",
                "avatar": "http://xxx.com/avatar/1.jpg",
                "createTime": "2026-01-01T10:00:00",
                "updateTime": "2026-01-10T15:30:00"
            }
        ],
        "pageNum": 1,
        "pageSize": 10,
        "pages": 10
    }
}
```

---

### 1.2 获取客户详情

| 属性 | 值 |
|------|-----|
| **接口名称** | 根据ID获取客户详情 |
| **请求方式** | GET |
| **请求URL** | `/api/customer/{id}` |

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 客户ID |

#### 响应示例
```json
{
    "code": 200,
    "message": "操作成功",
    "data": {
        "id": 1,
        "userName": "zhangsan",
        "realName": "张三",
        "gender": 1,
        "age": 30,
        "phone": "13800138000",
        "email": "zhangsan@example.com",
        "role": "user",
        "status": 1,
        "address": "北京市朝阳区XX小区1号楼101室",
        "payStatus": "正常",
        "houseInfo": "1号楼1单元101室",
        "houseProperty": "京房权证朝字第20150001号",
        "avatar": "http://xxx.com/avatar/1.jpg",
        "createTime": "2026-01-01T10:00:00",
        "updateTime": "2026-01-10T15:30:00"
    }
}
```

#### 错误场景
| 错误码 | 错误信息 | 场景说明 |
|--------|----------|----------|
| 200 | 客户不存在 | 指定ID的客户不存在 |

---

### 1.3 更新客户信息

| 属性 | 值 |
|------|-----|
| **接口名称** | 更新客户信息 |
| **请求方式** | PUT |
| **请求URL** | `/api/customer/{id}` |

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 客户ID |

#### 请求体 (JSON)
```json
{
    "realName": "张三",
    "gender": 1,
    "age": 31,
    "phone": "13800138001",
    "email": "zhangsan_new@example.com",
    "address": "北京市朝阳区XX小区1号楼102室",
    "payStatus": "正常",
    "houseInfo": "1号楼1单元102室",
    "houseProperty": "京房权证朝字第20150002号"
}
```

#### 响应示例
```json
{
    "code": 200,
    "message": "更新成功",
    "data": null
}
```

---

### 1.4 更新客户状态

| 属性 | 值 |
|------|-----|
| **接口名称** | 更新客户状态（启用/禁用） |
| **请求方式** | PUT |
| **请求URL** | `/api/customer/{id}/status` |

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 客户ID |

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| status | Integer | 是 | 状态：0-禁用，1-启用 |

#### 响应示例
```json
{
    "code": 200,
    "message": "状态更新成功",
    "data": null
}
```

---

### 1.5 删除客户

| 属性 | 值 |
|------|-----|
| **接口名称** | 删除客户 |
| **请求方式** | DELETE |
| **请求URL** | `/api/customer/{id}` |

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 客户ID |

#### 响应示例
```json
{
    "code": 200,
    "message": "删除成功",
    "data": null
}
```

---

## 2. 在线报修管理模块

### 2.1 创建报修工单

| 属性 | 值 |
|------|-----|
| **接口名称** | 创建报修工单 |
| **请求方式** | POST |
| **请求URL** | `/api/repair` |

#### 请求体 (JSON)
```json
{
    "customerId": 1,
    "customerName": "张三",
    "contactPhone": "13800138000",
    "address": "1号楼1单元101室",
    "repairType": 1,
    "repairContent": "厨房水龙头漏水，需要更换",
    "images": "[\"http://xxx.com/img1.jpg\", \"http://xxx.com/img2.jpg\"]",
    "urgencyLevel": 2
}
```

#### 请求参数说明

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| customerId | Long | 是 | 报修客户ID |
| customerName | String | 是 | 报修人姓名 |
| contactPhone | String | 是 | 联系电话 |
| address | String | 是 | 报修地址 |
| repairType | Integer | 是 | 报修类型：1-水电维修 2-门窗维修 3-公共设施 4-其他 |
| repairContent | String | 是 | 报修内容描述 |
| images | String | 否 | 图片地址(JSON数组字符串) |
| urgencyLevel | Integer | 否 | 紧急程度：1-一般 2-紧急 3-非常紧急，默认1 |

#### 响应示例
```json
{
    "code": 200,
    "message": "创建成功",
    "data": {
        "id": 1,
        "orderNo": "RO1711353600000a1b2",
        "customerId": 1,
        "customerName": "张三",
        "contactPhone": "13800138000",
        "address": "1号楼1单元101室",
        "repairType": 1,
        "repairContent": "厨房水龙头漏水，需要更换",
        "images": "[\"http://xxx.com/img1.jpg\", \"http://xxx.com/img2.jpg\"]",
        "urgencyLevel": 2,
        "status": 0,
        "createTime": "2026-03-25T10:00:00"
    }
}
```

---

### 2.2 获取工单列表

| 属性 | 值 |
|------|-----|
| **接口名称** | 获取报修工单列表（分页） |
| **请求方式** | GET |
| **请求URL** | `/api/repair/list` |

#### 请求参数

| 参数名 | 类型 | 必填 | 默认值 | 说明 |
|--------|------|------|--------|------|
| pageNum | Integer | 否 | 1 | 页码 |
| pageSize | Integer | 否 | 10 | 每页条数 |
| status | Integer | 否 | - | 状态筛选：0-待处理 1-处理中 2-已完成 3-已关闭 4-已取消 |
| customerId | Long | 否 | - | 客户ID筛选 |

#### 响应示例
```json
{
    "code": 200,
    "message": "操作成功",
    "data": {
        "total": 50,
        "list": [
            {
                "id": 1,
                "orderNo": "RO1711353600000a1b2",
                "customerId": 1,
                "customerName": "张三",
                "contactPhone": "13800138000",
                "address": "1号楼1单元101室",
                "repairType": 1,
                "repairContent": "厨房水龙头漏水，需要更换",
                "urgencyLevel": 2,
                "status": 0,
                "assigneeId": null,
                "assigneeName": null,
                "createTime": "2026-03-25T10:00:00"
            }
        ],
        "pageNum": 1,
        "pageSize": 10,
        "pages": 5
    }
}
```

---

### 2.3 获取工单详情

| 属性 | 值 |
|------|-----|
| **接口名称** | 根据ID获取工单详情 |
| **请求方式** | GET |
| **请求URL** | `/api/repair/{id}` |

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 工单ID |

#### 响应示例
```json
{
    "code": 200,
    "message": "操作成功",
    "data": {
        "id": 1,
        "orderNo": "RO1711353600000a1b2",
        "customerId": 1,
        "customerName": "张三",
        "contactPhone": "13800138000",
        "address": "1号楼1单元101室",
        "repairType": 1,
        "repairContent": "厨房水龙头漏水，需要更换",
        "images": "[\"http://xxx.com/img1.jpg\"]",
        "urgencyLevel": 2,
        "status": 1,
        "assigneeId": 10,
        "assigneeName": "李维修",
        "assignTime": "2026-03-25T11:00:00",
        "completeTime": null,
        "repairResult": null,
        "feedback": null,
        "rating": null,
        "createTime": "2026-03-25T10:00:00",
        "updateTime": "2026-03-25T11:00:00"
    }
}
```

---

### 2.4 指派维修人员

| 属性 | 值 |
|------|-----|
| **接口名称** | 指派维修人员 |
| **请求方式** | PUT |
| **请求URL** | `/api/repair/{id}/assign` |

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 工单ID |

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| assigneeId | Long | 是 | 维修人员ID |
| assigneeName | String | 是 | 维修人员姓名 |

#### 响应示例
```json
{
    "code": 200,
    "message": "指派成功",
    "data": null
}
```

---

### 2.5 完成工单

| 属性 | 值 |
|------|-----|
| **接口名称** | 完成维修工单 |
| **请求方式** | PUT |
| **请求URL** | `/api/repair/{id}/complete` |

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 工单ID |

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| repairResult | String | 是 | 维修结果说明 |

#### 响应示例
```json
{
    "code": 200,
    "message": "已完成",
    "data": null
}
```

---

### 2.6 取消工单

| 属性 | 值 |
|------|-----|
| **接口名称** | 取消报修工单 |
| **请求方式** | PUT |
| **请求URL** | `/api/repair/{id}/cancel` |

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 工单ID |

#### 响应示例
```json
{
    "code": 200,
    "message": "已取消",
    "data": null
}
```

#### 错误场景
| 错误码 | 错误信息 | 场景说明 |
|--------|----------|----------|
| 400 | 该工单状态不允许取消 | 工单已完成或已关闭 |

---

### 2.7 获取工单统计

| 属性 | 值 |
|------|-----|
| **接口名称** | 获取工单统计数据 |
| **请求方式** | GET |
| **请求URL** | `/api/repair/statistics` |

#### 响应示例
```json
{
    "code": 200,
    "message": "操作成功",
    "data": {
        "pending": 10,
        "processing": 5,
        "completed": 80,
        "cancelled": 5
    }
}
```

---

## 3. 车位信息管理模块

### 3.1 创建车位

| 属性 | 值 |
|------|-----|
| **接口名称** | 创建车位信息 |
| **请求方式** | POST |
| **请求URL** | `/api/parking/space` |

#### 请求体 (JSON)
```json
{
    "spaceNo": "A-001",
    "areaCode": "A",
    "areaName": "A区地下停车场",
    "floor": -1,
    "spaceType": 1,
    "price": 150000.00,
    "rentPrice": 500.00,
    "areaSize": 15.5,
    "remark": "靠近电梯口"
}
```

#### 请求参数说明

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| spaceNo | String | 是 | 车位编号（唯一） |
| areaCode | String | 否 | 区域编码 |
| areaName | String | 否 | 区域名称 |
| floor | Integer | 否 | 所在楼层 |
| spaceType | Integer | 否 | 车位类型：1-普通 2-子母 3-加宽，默认1 |
| price | BigDecimal | 否 | 销售价格 |
| rentPrice | BigDecimal | 否 | 月租金 |
| areaSize | BigDecimal | 否 | 车位面积(平方米) |
| remark | String | 否 | 备注 |

#### 响应示例
```json
{
    "code": 200,
    "message": "创建成功",
    "data": {
        "id": 1,
        "spaceNo": "A-001",
        "areaCode": "A",
        "areaName": "A区地下停车场",
        "floor": -1,
        "spaceType": 1,
        "status": 0,
        "price": 150000.00,
        "rentPrice": 500.00,
        "areaSize": 15.5,
        "remark": "靠近电梯口",
        "createTime": "2026-03-25T10:00:00"
    }
}
```

---

### 3.2 获取车位列表

| 属性 | 值 |
|------|-----|
| **接口名称** | 获取车位列表（分页） |
| **请求方式** | GET |
| **请求URL** | `/api/parking/space/list` |

#### 请求参数

| 参数名 | 类型 | 必填 | 默认值 | 说明 |
|--------|------|------|--------|------|
| pageNum | Integer | 否 | 1 | 页码 |
| pageSize | Integer | 否 | 10 | 每页条数 |
| status | Integer | 否 | - | 状态：0-空闲 1-已租 2-已售 3-维护中 |
| ownerId | Long | 否 | - | 业主ID筛选 |

#### 响应示例
```json
{
    "code": 200,
    "message": "操作成功",
    "data": {
        "total": 200,
        "list": [
            {
                "id": 1,
                "spaceNo": "A-001",
                "areaCode": "A",
                "areaName": "A区地下停车场",
                "floor": -1,
                "spaceType": 1,
                "status": 0,
                "ownerId": null,
                "ownerName": null,
                "ownerPhone": null,
                "price": 150000.00,
                "rentPrice": 500.00,
                "areaSize": 15.5,
                "remark": "靠近电梯口"
            }
        ],
        "pageNum": 1,
        "pageSize": 10,
        "pages": 20
    }
}
```

---

### 3.3 更新车位状态

| 属性 | 值 |
|------|-----|
| **接口名称** | 更新车位状态 |
| **请求方式** | PUT |
| **请求URL** | `/api/parking/space/{id}/status` |

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 车位ID |

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| status | Integer | 是 | 状态：0-空闲 1-已租 2-已售 3-维护中 |

#### 响应示例
```json
{
    "code": 200,
    "message": "状态更新成功",
    "data": null
}
```

---

### 3.4 获取车位统计

| 属性 | 值 |
|------|-----|
| **接口名称** | 获取车位统计数据 |
| **请求方式** | GET |
| **请求URL** | `/api/parking/space/statistics` |

#### 响应示例
```json
{
    "code": 200,
    "message": "操作成功",
    "data": {
        "available": 50,
        "rented": 80,
        "sold": 65,
        "maintenance": 5
    }
}
```

---

## 4. 车位租买管理模块

### 4.1 创建租买申请

| 属性 | 值 |
|------|-----|
| **接口名称** | 创建车位租买申请 |
| **请求方式** | POST |
| **请求URL** | `/api/parking/rental` |

#### 请求体 (JSON)
```json
{
    "spaceId": 1,
    "customerId": 1,
    "customerName": "张三",
    "customerPhone": "13800138000",
    "dealType": 1,
    "startDate": "2026-04-01",
    "endDate": "2027-03-31",
    "dealPrice": 6000.00,
    "paymentMethod": 3,
    "remark": "租期一年，按月支付"
}
```

#### 请求参数说明

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| spaceId | Long | 是 | 车位ID |
| customerId | Long | 是 | 客户ID |
| customerName | String | 是 | 客户姓名 |
| customerPhone | String | 否 | 客户电话 |
| dealType | Integer | 是 | 交易类型：1-租赁 2-购买 |
| startDate | Date | 否 | 开始日期（租赁必填） |
| endDate | Date | 否 | 结束日期（租赁必填） |
| dealPrice | BigDecimal | 是 | 成交价格 |
| paymentMethod | Integer | 否 | 付款方式：1-全款 2-分期 3-月付 |
| remark | String | 否 | 备注 |

#### 响应示例
```json
{
    "code": 200,
    "message": "创建成功",
    "data": {
        "id": 1,
        "contractNo": "CT1711353600000a1b2",
        "spaceId": 1,
        "spaceNo": "A-001",
        "customerId": 1,
        "customerName": "张三",
        "customerPhone": "13800138000",
        "dealType": 1,
        "startDate": "2026-04-01",
        "endDate": "2027-03-31",
        "dealPrice": 6000.00,
        "paymentMethod": 3,
        "paymentStatus": 0,
        "status": 0,
        "createTime": "2026-03-25T10:00:00"
    }
}
```

---

### 4.2 审核租买申请

| 属性 | 值 |
|------|-----|
| **接口名称** | 审核通过租买申请 |
| **请求方式** | PUT |
| **请求URL** | `/api/parking/rental/{id}/approve` |

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 租买记录ID |

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| adminId | Long | 是 | 管理员ID |
| adminName | String | 是 | 管理员姓名 |

#### 响应示例
```json
{
    "code": 200,
    "message": "审核通过",
    "data": null
}
```

---

## 5. 社区信息管理模块

### 5.1 创建社区

| 属性 | 值 |
|------|-----|
| **接口名称** | 创建社区信息 |
| **请求方式** | POST |
| **请求URL** | `/api/community` |

#### 请求体 (JSON)
```json
{
    "name": "阳光花园小区",
    "code": "YGHY001",
    "address": "北京市朝阳区阳光花园路1号",
    "totalArea": 50000.00,
    "totalBuildings": 20,
    "totalUnits": 80,
    "totalHouseholds": 1600,
    "developer": "阳光地产有限公司",
    "propertyCompany": "阳光物业管理有限公司",
    "contactPhone": "010-12345678",
    "description": "高档住宅小区，环境优美"
}
```

#### 响应示例
```json
{
    "code": 200,
    "message": "创建成功",
    "data": {
        "id": 1,
        "name": "阳光花园小区",
        "code": "YGHY001",
        "address": "北京市朝阳区阳光花园路1号",
        "totalArea": 50000.00,
        "totalBuildings": 20,
        "totalUnits": 80,
        "totalHouseholds": 1600,
        "status": 1,
        "createTime": "2026-03-25T10:00:00"
    }
}
```

---

### 5.2 获取社区列表

| 属性 | 值 |
|------|-----|
| **接口名称** | 获取社区列表（分页） |
| **请求方式** | GET |
| **请求URL** | `/api/community/list` |

#### 请求参数

| 参数名 | 类型 | 必填 | 默认值 | 说明 |
|--------|------|------|--------|------|
| pageNum | Integer | 否 | 1 | 页码 |
| pageSize | Integer | 否 | 10 | 每页条数 |
| status | Integer | 否 | - | 状态：0-停用 1-启用 |

#### 响应示例
```json
{
    "code": 200,
    "message": "操作成功",
    "data": {
        "total": 5,
        "list": [
            {
                "id": 1,
                "name": "阳光花园小区",
                "code": "YGHY001",
                "address": "北京市朝阳区阳光花园路1号",
                "totalBuildings": 20,
                "totalHouseholds": 1600,
                "propertyCompany": "阳光物业管理有限公司",
                "contactPhone": "010-12345678",
                "status": 1
            }
        ],
        "pageNum": 1,
        "pageSize": 10,
        "pages": 1
    }
}
```

---

## 6. 楼栋管理模块

### 6.1 创建楼栋

| 属性 | 值 |
|------|-----|
| **接口名称** | 创建楼栋信息 |
| **请求方式** | POST |
| **请求URL** | `/api/building` |

#### 请求体 (JSON)
```json
{
    "communityId": 1,
    "buildingNo": "1",
    "buildingName": "1号楼",
    "buildingType": 1,
    "totalFloors": 18,
    "totalUnits": 4,
    "totalHouseholds": 72,
    "buildYear": 2020
}
```

#### 请求参数说明

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| communityId | Long | 是 | 社区ID |
| buildingNo | String | 是 | 楼栋编号 |
| buildingName | String | 是 | 楼栋名称 |
| buildingType | Integer | 否 | 类型：1-住宅 2-商铺 3-办公，默认1 |
| totalFloors | Integer | 否 | 总层数 |
| totalUnits | Integer | 否 | 总单元数 |
| totalHouseholds | Integer | 否 | 总户数 |
| buildYear | Integer | 否 | 建造年份 |

#### 响应示例
```json
{
    "code": 200,
    "message": "创建成功",
    "data": {
        "id": 1,
        "communityId": 1,
        "buildingNo": "1",
        "buildingName": "1号楼",
        "buildingType": 1,
        "totalFloors": 18,
        "totalUnits": 4,
        "totalHouseholds": 72,
        "buildYear": 2020,
        "status": 1
    }
}
```

---

### 6.2 获取楼栋列表

| 属性 | 值 |
|------|-----|
| **接口名称** | 获取楼栋列表（分页） |
| **请求方式** | GET |
| **请求URL** | `/api/building/list` |

#### 请求参数

| 参数名 | 类型 | 必填 | 默认值 | 说明 |
|--------|------|------|--------|------|
| pageNum | Integer | 否 | 1 | 页码 |
| pageSize | Integer | 否 | 10 | 每页条数 |
| communityId | Long | 否 | - | 社区ID筛选 |

---

## 7. 单元管理模块

### 7.1 创建单元

| 属性 | 值 |
|------|-----|
| **接口名称** | 创建单元信息 |
| **请求方式** | POST |
| **请求URL** | `/api/unit` |

#### 请求体 (JSON)
```json
{
    "buildingId": 1,
    "unitNo": "1",
    "unitName": "1单元",
    "totalFloors": 18,
    "householdsPerFloor": 4,
    "totalHouseholds": 72,
    "hasElevator": 1
}
```

#### 响应示例
```json
{
    "code": 200,
    "message": "创建成功",
    "data": {
        "id": 1,
        "buildingId": 1,
        "unitNo": "1",
        "unitName": "1单元",
        "totalFloors": 18,
        "householdsPerFloor": 4,
        "totalHouseholds": 72,
        "hasElevator": 1,
        "status": 1
    }
}
```

---

## 8. 房屋管理模块

### 8.1 创建房屋

| 属性 | 值 |
|------|-----|
| **接口名称** | 创建房屋信息 |
| **请求方式** | POST |
| **请求URL** | `/api/house` |

#### 请求体 (JSON)
```json
{
    "unitId": 1,
    "buildingId": 1,
    "communityId": 1,
    "houseNo": "101",
    "floor": 1,
    "roomCount": 3,
    "hallCount": 2,
    "areaSize": 120.50,
    "houseType": "三室两厅",
    "orientation": "南北通透",
    "decoration": 3,
    "propertyType": 1
}
```

#### 请求参数说明

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| unitId | Long | 是 | 单元ID |
| buildingId | Long | 是 | 楼栋ID |
| communityId | Long | 是 | 社区ID |
| houseNo | String | 是 | 房屋编号（如：101） |
| floor | Integer | 是 | 所在楼层 |
| roomCount | Integer | 否 | 房间数 |
| hallCount | Integer | 否 | 客厅数 |
| areaSize | BigDecimal | 否 | 面积(平方米) |
| houseType | String | 否 | 户型描述 |
| orientation | String | 否 | 朝向 |
| decoration | Integer | 否 | 装修：1-毛坯 2-简装 3-精装 4-豪装 |
| propertyType | Integer | 否 | 物业类型：1-住宅 2-商铺 3-办公 |

#### 响应示例
```json
{
    "code": 200,
    "message": "创建成功",
    "data": {
        "id": 1,
        "unitId": 1,
        "buildingId": 1,
        "communityId": 1,
        "houseNo": "101",
        "floor": 1,
        "roomCount": 3,
        "hallCount": 2,
        "areaSize": 120.50,
        "houseType": "三室两厅",
        "orientation": "南北通透",
        "decoration": 3,
        "propertyType": 1,
        "status": 0
    }
}
```

---

## 9. 居民档案管理模块

### 9.1 创建居民档案

| 属性 | 值 |
|------|-----|
| **接口名称** | 创建居民档案 |
| **请求方式** | POST |
| **请求URL** | `/api/resident` |

#### 请求体 (JSON)
```json
{
    "communityId": 1,
    "houseId": 1,
    "name": "张三",
    "gender": 1,
    "birthDate": "1990-05-15",
    "idCard": "110105199005150011",
    "phone": "13800138000",
    "residentType": 1,
    "relationToOwner": "本人",
    "moveInDate": "2020-01-01",
    "isOwner": 1,
    "emergencyContact": "张父",
    "emergencyPhone": "13900139000"
}
```

#### 请求参数说明

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| communityId | Long | 是 | 社区ID |
| houseId | Long | 否 | 房屋ID |
| name | String | 是 | 姓名 |
| gender | Integer | 否 | 性别：0-未知 1-男 2-女 |
| birthDate | Date | 否 | 出生日期 |
| idCard | String | 否 | 身份证号（唯一） |
| phone | String | 否 | 联系电话 |
| residentType | Integer | 否 | 居住类型：1-业主 2-租户 3-家属 |
| relationToOwner | String | 否 | 与业主关系 |
| moveInDate | Date | 否 | 入住日期 |
| isOwner | Integer | 否 | 是否为业主：0-否 1-是 |
| emergencyContact | String | 否 | 紧急联系人 |
| emergencyPhone | String | 否 | 紧急联系电话 |

#### 响应示例
```json
{
    "code": 200,
    "message": "创建成功",
    "data": {
        "id": 1,
        "communityId": 1,
        "houseId": 1,
        "name": "张三",
        "gender": 1,
        "birthDate": "1990-05-15",
        "idCard": "110105199005150011",
        "phone": "13800138000",
        "residentType": 1,
        "relationToOwner": "本人",
        "moveInDate": "2020-01-01",
        "isOwner": 1,
        "status": 1,
        "createTime": "2026-03-25T10:00:00"
    }
}
```

---

### 9.2 搜索居民

| 属性 | 值 |
|------|-----|
| **接口名称** | 根据姓名搜索居民 |
| **请求方式** | GET |
| **请求URL** | `/api/resident/list` |

#### 请求参数

| 参数名 | 类型 | 必填 | 默认值 | 说明 |
|--------|------|------|--------|------|
| pageNum | Integer | 否 | 1 | 页码 |
| pageSize | Integer | 否 | 10 | 每页条数 |
| communityId | Long | 否 | - | 社区ID筛选 |
| houseId | Long | 否 | - | 房屋ID筛选 |
| name | String | 否 | - | 姓名关键字 |

---

## 10. 服务分类管理模块

### 10.1 创建服务分类

| 属性 | 值 |
|------|-----|
| **接口名称** | 创建服务分类 |
| **请求方式** | POST |
| **请求URL** | `/api/service/category` |

#### 请求体 (JSON)
```json
{
    "name": "餐饮美食",
    "code": "food",
    "icon": "food-icon",
    "sortOrder": 1,
    "description": "周边餐饮美食服务"
}
```

#### 响应示例
```json
{
    "code": 200,
    "message": "创建成功",
    "data": {
        "id": 1,
        "name": "餐饮美食",
        "code": "food",
        "icon": "food-icon",
        "sortOrder": 1,
        "description": "周边餐饮美食服务",
        "status": 1
    }
}
```

---

## 11. 商户管理模块

### 11.1 创建商户

| 属性 | 值 |
|------|-----|
| **接口名称** | 创建商户信息 |
| **请求方式** | POST |
| **请求URL** | `/api/merchant` |

#### 请求体 (JSON)
```json
{
    "name": "阳光便民超市",
    "categoryId": 5,
    "contactPerson": "王经理",
    "contactPhone": "010-87654321",
    "address": "阳光花园小区东门",
    "longitude": 116.407526,
    "latitude": 39.904030,
    "businessHours": "08:00-22:00",
    "description": "社区便利店，提供日用百货",
    "logo": "http://xxx.com/logo.jpg",
    "rating": 4.5
}
```

#### 响应示例
```json
{
    "code": 200,
    "message": "创建成功",
    "data": {
        "id": 1,
        "name": "阳光便民超市",
        "categoryId": 5,
        "contactPerson": "王经理",
        "contactPhone": "010-87654321",
        "address": "阳光花园小区东门",
        "longitude": 116.407526,
        "latitude": 39.904030,
        "businessHours": "08:00-22:00",
        "description": "社区便利店，提供日用百货",
        "logo": "http://xxx.com/logo.jpg",
        "rating": 4.5,
        "status": 1
    }
}
```

---

## 12. 问卷调查管理模块

### 12.1 创建问卷

| 属性 | 值 |
|------|-----|
| **接口名称** | 创建问卷调查 |
| **请求方式** | POST |
| **请求URL** | `/api/survey` |

#### 请求体 (JSON)
```json
{
    "title": "2026年物业服务满意度调查",
    "description": "为提升物业服务质量，请您如实填写",
    "surveyType": 1,
    "startTime": "2026-04-01T00:00:00",
    "endTime": "2026-04-30T23:59:59",
    "isAnonymous": 0,
    "maxAnswers": 1000,
    "adminId": 1,
    "adminName": "管理员"
}
```

#### 请求参数说明

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| title | String | 是 | 问卷标题 |
| description | String | 否 | 问卷描述 |
| surveyType | Integer | 否 | 类型：1-满意度调查 2-意见征集 3-其他 |
| startTime | Date | 否 | 开始时间 |
| endTime | Date | 否 | 结束时间 |
| isAnonymous | Integer | 否 | 是否匿名：0-否 1-是 |
| maxAnswers | Integer | 否 | 最大答卷数（0为不限） |

#### 响应示例
```json
{
    "code": 200,
    "message": "创建成功",
    "data": {
        "id": 1,
        "title": "2026年物业服务满意度调查",
        "description": "为提升物业服务质量，请您如实填写",
        "surveyType": 1,
        "startTime": "2026-04-01T00:00:00",
        "endTime": "2026-04-30T23:59:59",
        "isAnonymous": 0,
        "maxAnswers": 1000,
        "currentAnswers": 0,
        "status": 0,
        "adminId": 1,
        "adminName": "管理员"
    }
}
```

---

### 12.2 发布问卷

| 属性 | 值 |
|------|-----|
| **接口名称** | 发布问卷调查 |
| **请求方式** | PUT |
| **请求URL** | `/api/survey/{id}/publish` |

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 问卷ID |

#### 响应示例
```json
{
    "code": 200,
    "message": "发布成功",
    "data": null
}
```

---

### 12.3 结束问卷

| 属性 | 值 |
|------|-----|
| **接口名称** | 结束问卷调查 |
| **请求方式** | PUT |
| **请求URL** | `/api/survey/{id}/end` |

#### 响应示例
```json
{
    "code": 200,
    "message": "已结束",
    "data": null
}
```

---

### 12.4 获取问卷统计

| 属性 | 值 |
|------|-----|
| **接口名称** | 获取问卷统计数据 |
| **请求方式** | GET |
| **请求URL** | `/api/survey/statistics` |

#### 响应示例
```json
{
    "code": 200,
    "message": "操作成功",
    "data": {
        "draft": 5,
        "ongoing": 3,
        "ended": 20
    }
}
```

---

## 13. 通知公告管理模块

### 13.1 创建公告

| 属性 | 值 |
|------|-----|
| **接口名称** | 创建通知公告 |
| **请求方式** | POST |
| **请求URL** | `/api/notice` |

#### 请求体 (JSON)
```json
{
    "title": "关于小区电梯维保的通知",
    "content": "各位业主：本小区电梯将于2026年4月10日进行年度维保，届时1号楼1单元电梯将暂停使用...",
    "noticeType": 3,
    "expireTime": "2026-04-10T18:00:00",
    "isTop": 1,
    "targetType": 0,
    "coverImage": "http://xxx.com/cover.jpg",
    "attachments": "[\"http://xxx.com/file1.pdf\"]"
}
```

#### 请求参数说明

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| title | String | 是 | 公告标题 |
| content | String | 是 | 公告内容 |
| noticeType | Integer | 否 | 类型：1-通知 2-公告 3-紧急通知 4-活动通知 |
| expireTime | Date | 否 | 过期时间 |
| isTop | Integer | 否 | 是否置顶：0-否 1-是 |
| targetType | Integer | 否 | 目标类型：0-全部 1-指定社区 2-指定用户 |
| targetIds | String | 否 | 目标ID列表(JSON数组) |
| coverImage | String | 否 | 封面图片URL |
| attachments | String | 否 | 附件列表(JSON数组) |

#### 响应示例
```json
{
    "code": 200,
    "message": "创建成功",
    "data": {
        "id": 1,
        "title": "关于小区电梯维保的通知",
        "content": "各位业主：本小区电梯将于2026年4月10日进行年度维保...",
        "noticeType": 3,
        "publishTime": null,
        "expireTime": "2026-04-10T18:00:00",
        "isTop": 1,
        "targetType": 0,
        "readCount": 0,
        "coverImage": "http://xxx.com/cover.jpg",
        "status": 0
    }
}
```

---

### 13.2 发布公告

| 属性 | 值 |
|------|-----|
| **接口名称** | 发布通知公告 |
| **请求方式** | PUT |
| **请求URL** | `/api/notice/{id}/publish` |

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 公告ID |

#### 请求参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| adminId | Long | 是 | 发布管理员ID |
| adminName | String | 是 | 发布管理员姓名 |

#### 响应示例
```json
{
    "code": 200,
    "message": "发布成功",
    "data": null
}
```

---

### 13.3 撤回公告

| 属性 | 值 |
|------|-----|
| **接口名称** | 撤回通知公告 |
| **请求方式** | PUT |
| **请求URL** | `/api/notice/{id}/withdraw` |

#### 响应示例
```json
{
    "code": 200,
    "message": "已撤回",
    "data": null
}
```

---

### 13.4 获取公告统计

| 属性 | 值 |
|------|-----|
| **接口名称** | 获取公告统计数据 |
| **请求方式** | GET |
| **请求URL** | `/api/notice/statistics` |

#### 响应示例
```json
{
    "code": 200,
    "message": "操作成功",
    "data": {
        "draft": 5,
        "published": 10,
        "withdrawn": 2
    }
}
```

---

## 14. 通用错误码

### 14.1 HTTP状态码

| 状态码 | 说明 |
|--------|------|
| 200 | 请求成功 |
| 400 | 请求参数错误 |
| 401 | 未授权，请先登录 |
| 403 | 无权限访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

### 14.2 业务错误码

| 错误码 | 错误信息 | 场景说明 |
|--------|----------|----------|
| 400 | 用户名或密码错误 | 登录失败 |
| 400 | 账号已被禁用 | 用户状态为禁用 |
| 400 | 用户名已存在 | 注册时用户名重复 |
| 400 | 车位编号已存在 | 创建车位时编号重复 |
| 400 | 该车位不可租买 | 车位状态不允许租买 |
| 400 | 该工单状态不允许取消 | 工单已完成或已关闭 |
| 400 | 社区编码已存在 | 创建社区时编码重复 |
| 400 | 分类编码已存在 | 创建服务分类时编码重复 |
| 400 | 该身份证号已登记 | 居民档案身份证号重复 |
| 404 | 客户不存在 | 指定ID的客户不存在 |
| 404 | 工单不存在 | 指定ID的工单不存在 |
| 404 | 车位不存在 | 指定ID的车位不存在 |
| 404 | 租买记录不存在 | 指定ID的记录不存在 |
| 404 | 社区不存在 | 指定ID的社区不存在 |
| 404 | 楼栋不存在 | 指定ID的楼栋不存在 |
| 404 | 单元不存在 | 指定ID的单元不存在 |
| 404 | 房屋不存在 | 指定ID的房屋不存在 |
| 404 | 居民不存在 | 指定ID的居民不存在 |
| 404 | 分类不存在 | 指定ID的分类不存在 |
| 404 | 商户不存在 | 指定ID的商户不存在 |
| 404 | 问卷不存在 | 指定ID的问卷不存在 |
| 404 | 公告不存在 | 指定ID的公告不存在 |

### 14.3 参数校验错误示例

```json
{
    "code": 400,
    "message": "参数校验失败: 用户名不能为空",
    "data": null
}
```

---

## 附录：数据字典

### 状态枚举值

#### 通用状态
| 值 | 说明 |
|----|------|
| 0 | 禁用/停用 |
| 1 | 启用/正常 |

#### 报修工单状态
| 值 | 说明 |
|----|------|
| 0 | 待处理 |
| 1 | 处理中 |
| 2 | 已完成 |
| 3 | 已关闭 |
| 4 | 已取消 |

#### 车位状态
| 值 | 说明 |
|----|------|
| 0 | 空闲 |
| 1 | 已租 |
| 2 | 已售 |
| 3 | 维护中 |

#### 问卷状态
| 值 | 说明 |
|----|------|
| 0 | 草稿 |
| 1 | 进行中 |
| 2 | 已结束 |

#### 公告状态
| 值 | 说明 |
|----|------|
| 0 | 草稿 |
| 1 | 已发布 |
| 2 | 已撤回 |

#### 报修类型
| 值 | 说明 |
|----|------|
| 1 | 水电维修 |
| 2 | 门窗维修 |
| 3 | 公共设施 |
| 4 | 其他 |

#### 紧急程度
| 值 | 说明 |
|----|------|
| 1 | 一般 |
| 2 | 紧急 |
| 3 | 非常紧急 |

#### 车位类型
| 值 | 说明 |
|----|------|
| 1 | 普通车位 |
| 2 | 子母车位 |
| 3 | 加宽车位 |

#### 交易类型
| 值 | 说明 |
|----|------|
| 1 | 租赁 |
| 2 | 购买 |

#### 付款方式
| 值 | 说明 |
|----|------|
| 1 | 全款 |
| 2 | 分期 |
| 3 | 月付 |

#### 性别
| 值 | 说明 |
|----|------|
| 0 | 未知 |
| 1 | 男 |
| 2 | 女 |

#### 居住类型
| 值 | 说明 |
|----|------|
| 1 | 业主 |
| 2 | 租户 |
| 3 | 家属 |

#### 楼栋类型
| 值 | 说明 |
|----|------|
| 1 | 住宅 |
| 2 | 商铺 |
| 3 | 办公 |

#### 装修情况
| 值 | 说明 |
|----|------|
| 1 | 毛坯 |
| 2 | 简装 |
| 3 | 精装 |
| 4 | 豪装 |

#### 公告类型
| 值 | 说明 |
|----|------|
| 1 | 通知 |
| 2 | 公告 |
| 3 | 紧急通知 |
| 4 | 活动通知 |

#### 问卷类型
| 值 | 说明 |
|----|------|
| 1 | 满意度调查 |
| 2 | 意见征集 |
| 3 | 其他 |

#### 问题类型
| 值 | 说明 |
|----|------|
| 1 | 单选 |
| 2 | 多选 |
| 3 | 填空 |
| 4 | 评分 |

---

> **文档维护人员**: 开发团队  
> **最后更新**: 2026-03-25  
> **联系方式**: dev@smartcommunity.com
