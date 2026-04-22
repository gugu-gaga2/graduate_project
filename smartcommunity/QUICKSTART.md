# 智慧社区管理系统 - 快速启动指南

## 问题：房产管理模块没有显示数据

### 原因分析
1. 数据库未初始化测试数据
2. 前端跨域配置问题
3. 后端API路径不匹配

### 解决步骤

## 1. 初始化数据库

### 方法一：使用MySQL命令行（推荐）
```bash
# 1. 打开MySQL命令行
mysql -u root -p

# 2. 执行以下命令
source d:/软金7班/graduate/code/smartcommunity/smartcommunity_admin/src/main/resources/sql/init_tables.sql;
source d:/软金7班/graduate/code/smartcommunity/smartcommunity_admin/src/main/resources/sql/insert_data.sql;
source d:/软金7班/graduate/code/smartcommunity/smartcommunity_admin/src/main/resources/sql/upgrade_house_rental_data.sql;
```

### 方法二：使用Navicat（图形化工具）
1. 右键点击 smartcommunity 数据库
2. 选择"运行SQL文件"
3. 依次执行：
   - init_tables.sql
   - insert_data.sql
   - upgrade_house_rental_data.sql

## 2. 启动后端服务

### 确保数据库配置正确
检查 `application.yml` 配置：
```yaml
spring:
  datasource:
    druid:
      username: root
      password: 123456
      url: jdbc:mysql://127.0.0.1:3306/smartcommunity?useUnicode=true&characterEncoding=UTF-8&allowMultiQueries=true&useSSL=false&serverTimezone=Asia/Shanghai
```

### 启动Spring Boot应用
```bash
# 进入项目目录
cd d:/软金7班/graduate/code/smartcommunity/smartcommunity_admin

# 使用Maven启动
mvn spring-boot:run

# 或者运行打包后的jar文件
java -jar target/smartcommunity_admin.jar
```

## 3. 测试后端API

### 使用Postman或浏览器测试：

#### 楼栋列表
```
GET http://localhost:8081/api/building/list?pageNum=1&pageSize=10
```

#### 单元列表
```
GET http://localhost:8081/api/unit/list?pageNum=1&pageSize=10
```

#### 房屋列表
```
GET http://localhost:8081/api/house/list?pageNum=1&pageSize=10
```

#### 可租买房屋列表
```
GET http://localhost:8081/api/house/available
```

#### 房屋租买申请列表
```
GET http://localhost:8081/api/house/rental/list?pageNum=1&pageSize=10
```

## 4. 验证数据完整性

执行SQL查询检查数据：
```sql
-- 社区数量
SELECT COUNT(*) FROM community; -- 应该有3条

-- 楼栋数量
SELECT COUNT(*) FROM building; -- 应该有8条

-- 单元数量
SELECT COUNT(*) FROM unit; -- 应该有6条

-- 房屋数量
SELECT COUNT(*) FROM house; -- 应该有12条（基础）或20条（包含租买测试数据）

-- 租买申请记录
SELECT COUNT(*) FROM house_rental; -- 应该有6条测试数据
```

## 5. 已完成的改进

### ✅ 数据库关联查询优化
- 楼栋查询包含社区名称
- 单元查询包含楼栋和社区名称
- 房屋查询包含楼栋、单元和社区名称

### ✅ 跨域配置
已添加 CorsFilter，允许前端跨域访问：
```java
@Bean
public CorsFilter corsFilter() {
    CorsConfiguration config = new CorsConfiguration();
    config.addAllowedOriginPattern("*");
    config.addAllowedHeader("*");
    config.addAllowedMethod("*");
    config.setAllowCredentials(true);
    config.setMaxAge(3600L);
    
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    
    return new CorsFilter(source);
}
```

### ✅ 房屋租买功能
- 用户提交租买申请
- 管理员审核通过/拒绝
- 审核通过后自动添加居民信息
- 更新房屋状态和业主信息

## 6. 前端对接说明

### API基础路径
```
http://localhost:8081/api
```

### 认证说明
大部分接口需要在请求头中携带Token：
```
Authorization: Bearer {token}
```

登录接口不需要Token：
```
POST http://localhost:8081/api/auth/login
{
  "username": "admin",
  "password": "123456"
}
```

### 返回数据格式
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 8,
    "list": [...],
    "pageNum": 1,
    "pageSize": 10
  }
}
```

## 7. 常见问题

### Q: 前端请求返回401未授权？
A: 需要先调用登录接口获取Token，然后在请求头中携带Token。

### Q: 跨域错误？
A: 已配置跨域，请重启后端服务。

### Q: 数据库连接失败？
A: 检查MySQL服务是否启动，用户名密码是否正确。

### Q: 表不存在错误？
A: 执行 init_tables.sql 创建表结构。

## 8. 默认账号

### 管理员账号
- 用户名: admin
- 密码: 123456

### 测试用户账号
需要手动注册或查看数据库中的customer表。

## 9. 周边服务模块（新增）

### 功能特性
- ✅ 基于位置的附近服务搜索
- ✅ 按分类筛选（餐饮、医疗、教育等8大类）
- ✅ 距离计算和智能排序
- ✅ 关键词搜索
- ✅ 服务详情展示
- ✅ 推荐服务（按评分）

### API接口

#### 获取服务分类
```
GET http://localhost:8081/api/nearby/categories
```

#### 获取周边服务列表
```
GET http://localhost:8081/api/nearby/services?longitude=116.482345&latitude=39.912345&radius=5000
```

#### 获取服务详情
```
GET http://localhost:8081/api/nearby/services/1?longitude=116.482345&latitude=39.912345
```

#### 搜索服务
```
GET http://localhost:8081/api/nearby/search?keyword=炸酱面&longitude=116.482345&latitude=39.912345
```

#### 获取推荐服务
```
GET http://localhost:8081/api/nearby/recommend?longitude=116.482345&latitude=39.912345&limit=10
```

#### 获取服务统计
```
GET http://localhost:8081/api/nearby/statistics?longitude=116.482345&latitude=39.912345&radius=5000
```

### 测试数据
```bash
# 执行测试数据脚本
source d:/软金7班/graduate/code/smartcommunity/smartcommunity_admin/src/main/resources/sql/nearby_service_data.sql;
```

### 文档
详细API文档请查看：`smartcommunity_admin/src/main/resources/doc/NearbyService_API.md`

## 10. 项目结构
```
smartcommunity/
├── smartcommunity_admin/         # 管理员端后端（端口8081）
│   ├── src/main/java/
│   │   └── com/example/smcom/
│   │       ├── controller/       # 控制器
│   │       ├── service/          # 业务逻辑
│   │       ├── mapper/           # 数据访问
│   │       ├── pojo/             # 实体类
│   │       └── common/           # 公共配置
│   └── src/main/resources/
│       ├── mapper/*.xml          # MyBatis映射文件
│       ├── sql/                  # 数据库脚本
│       └── application.yml       # 配置文件
└── smartcommunity_user/          # 用户端后端（端口8082）
```

## 10. 技术栈
- 后端: Spring Boot 2.x + MyBatis + MySQL
- 前端: Vue.js 3 + Vue Router + Axios
- 认证: JWT Token
- 密码加密: BCrypt

---
如有问题，请查看详细的数据库初始化指南：
`smartcommunity_admin/src/main/resources/sql/DATABASE_INIT_GUIDE.md`