/*
 Navicat Premium Dump SQL

 Source Server         : 192.168.159.110
 Source Server Type    : MySQL
 Source Server Version : 80045 (8.0.45)
 Source Host           : 192.168.159.110:3306
 Source Schema         : smartcommunity

 Target Server Type    : MySQL
 Target Server Version : 80045 (8.0.45)
 File Encoding         : 65001

 Date: 17/04/2026 18:30:08
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for admin
-- ----------------------------
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '管理员账号（唯一）',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码（BCrypt加密存储）',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '管理员真实姓名',
  `phone` char(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '管理员手机号（唯一）',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '管理员邮箱（唯一）',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_name`(`user_name` ASC) USING BTREE,
  UNIQUE INDEX `uk_phone`(`phone` ASC) USING BTREE,
  UNIQUE INDEX `uk_email`(`email` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '管理员表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of admin
-- ----------------------------
INSERT INTO `admin` VALUES (1, 'admin', '$2a$10$kLWTBDHSGOTGSM3EsEH4V.OLE9phY6s/I8z4E1un2CSsKnGeLrPYO', '管理员1号', '13800000001', 'admin@email.com', '2026-04-17 17:20:30', '2026-04-17 17:20:30');

-- ----------------------------
-- Table structure for building
-- ----------------------------
DROP TABLE IF EXISTS `building`;
CREATE TABLE `building`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '楼栋ID',
  `community_id` bigint NOT NULL COMMENT '社区ID',
  `building_no` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '楼栋编号',
  `building_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '楼栋名称',
  `building_type` tinyint NULL DEFAULT 1 COMMENT '楼栋类型: 1-住宅 2-商铺 3-办公',
  `total_floors` int NULL DEFAULT 0 COMMENT '总层数',
  `total_units` int NULL DEFAULT 0 COMMENT '总单元数',
  `total_households` int NULL DEFAULT 0 COMMENT '总户数',
  `build_year` int NULL DEFAULT NULL COMMENT '建造年份',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态: 0-停用 1-启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_community_building`(`community_id` ASC, `building_no` ASC) USING BTREE,
  INDEX `idx_community_id`(`community_id` ASC) USING BTREE,
  CONSTRAINT `fk_building_community` FOREIGN KEY (`community_id`) REFERENCES `community` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '楼栋信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of building
-- ----------------------------
INSERT INTO `building` VALUES (1, 1, 'A1', '1号楼', 1, 18, 3, 72, 2018, 0, '2026-04-14 23:01:11', '2026-04-17 11:10:01');
INSERT INTO `building` VALUES (2, 1, 'A2', '2号楼', 1, 18, 3, 72, 2018, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `building` VALUES (3, 1, 'A3', '3号楼', 1, 24, 3, 96, 2019, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `building` VALUES (4, 1, 'B1', '商业1号楼', 2, 3, 1, 12, 2018, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `building` VALUES (5, 1, 'B2', '商业2号楼', 2, 3, 1, 12, 2018, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `building` VALUES (6, 2, '1#', '1号楼', 1, 28, 4, 112, 2020, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `building` VALUES (7, 2, '2#', '2号楼', 1, 28, 4, 112, 2020, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `building` VALUES (8, 2, '3#', '3号楼', 1, 32, 4, 128, 2021, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');

-- ----------------------------
-- Table structure for community
-- ----------------------------
DROP TABLE IF EXISTS `community`;
CREATE TABLE `community`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '社区ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '社区名称',
  `code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '社区编码',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '社区地址',
  `total_area` decimal(10, 2) NULL DEFAULT NULL COMMENT '总面积(平方米)',
  `total_buildings` int NULL DEFAULT 0 COMMENT '总楼栋数',
  `total_units` int NULL DEFAULT 0 COMMENT '总单元数',
  `total_households` int NULL DEFAULT 0 COMMENT '总户数',
  `developer` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '开发商',
  `property_company` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '物业公司',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系电话',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '社区简介',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态: 0-停用 1-启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_code`(`code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '社区信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of community
-- ----------------------------
INSERT INTO `community` VALUES (1, '阳光花园社区', 'SUN001', '北京市朝阳区阳光大道100号', 85000.00, 12, 36, 864, '阳光置业集团', '阳光物业管理有限公司', '010-88888888', '高品质住宅社区，绿化率高，配套设施完善', 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `community` VALUES (2, '碧水蓝天社区', 'BLU002', '北京市海淀区碧水路200号', 120000.00, 18, 54, 1296, '碧水地产开发有限公司', '碧水物业服务有限公司', '010-66666666', '大型综合社区，毗邻公园，环境优美', 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `community` VALUES (3, '金色家园社区', 'GOL003', '北京市丰台区金色路50号', 65000.00, 8, 24, 576, '金色房产集团', '金色家园物业', '010-55555555', '成熟社区，交通便利，生活便捷', 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');

-- ----------------------------
-- Table structure for customer
-- ----------------------------
DROP TABLE IF EXISTS `customer`;
CREATE TABLE `customer`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名（登录账号，唯一）',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码（BCrypt加密存储）',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户真实姓名',
  `gender` tinyint(1) NULL DEFAULT 0 COMMENT '性别（0=未知，1=男，2=女）',
  `age` int NULL DEFAULT NULL COMMENT '用户年龄',
  `phone` char(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户手机号（唯一）',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态（0=禁用，1=启用）',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `userType` int NULL DEFAULT 0 COMMENT '用户类型（0=游客，1=居民，2=工作人员）',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_name`(`user_name` ASC) USING BTREE,
  UNIQUE INDEX `uk_phone`(`phone` ASC) USING BTREE,
  INDEX `idx_real_name`(`real_name` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of customer
-- ----------------------------
INSERT INTO `customer` VALUES (1, 'zhangsan', '$2a$10$0VlzCfL9uuRSCPG6fU6h3u9D52uEbipfjj781xWsZTulhr/JFKJ72', '张三', 1, 22, '13800100001', 1, '2026-04-17 17:12:16', '2026-04-17 17:12:16', 0);

-- ----------------------------
-- Table structure for house
-- ----------------------------
DROP TABLE IF EXISTS `house`;
CREATE TABLE `house`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '房屋ID',
  `unit_id` bigint NOT NULL COMMENT '单元ID',
  `building_id` bigint NOT NULL COMMENT '楼栋ID',
  `community_id` bigint NOT NULL COMMENT '社区ID',
  `house_no` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '房屋编号(如: 1-101)',
  `floor` int NOT NULL COMMENT '所在楼层',
  `room_count` int NULL DEFAULT 0 COMMENT '房间数',
  `hall_count` int NULL DEFAULT 0 COMMENT '客厅数',
  `area_size` decimal(10, 2) NULL DEFAULT NULL COMMENT '面积(平方米)',
  `house_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '户型(如: 3室2厅)',
  `orientation` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '朝向',
  `decoration` tinyint NULL DEFAULT NULL COMMENT '装修情况: 1-毛坯 2-简装 3-精装 4-豪装',
  `property_type` tinyint NULL DEFAULT 1 COMMENT '物业类型: 1-住宅 2-商铺 3-办公',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态: 0-空闲 1-自住 2-已售 3-已租',
  `rent_price` decimal(10, 2) NULL DEFAULT NULL COMMENT '月租金',
  `sale_price` decimal(10, 2) NULL DEFAULT NULL COMMENT '售价',
  `owner_id` bigint NULL DEFAULT NULL COMMENT '业主ID',
  `owner_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '业主姓名',
  `owner_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '业主电话',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '房屋描述',
  `images` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '房屋图片(JSON数组)',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `application_id` bigint NULL DEFAULT NULL COMMENT '关联申请表ID',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_unit_house`(`unit_id` ASC, `house_no` ASC) USING BTREE,
  INDEX `idx_building_id`(`building_id` ASC) USING BTREE,
  INDEX `idx_community_id`(`community_id` ASC) USING BTREE,
  INDEX `idx_owner_id`(`owner_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  CONSTRAINT `fk_house_building` FOREIGN KEY (`building_id`) REFERENCES `building` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_house_community` FOREIGN KEY (`community_id`) REFERENCES `community` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_house_unit` FOREIGN KEY (`unit_id`) REFERENCES `unit` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '房屋信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of house
-- ----------------------------
INSERT INTO `house` VALUES (1, 1, 1, 1, '1-101', 1, 3, 2, 120.50, '3室2厅', '南', 3, 1, 1, NULL, NULL, 1, '张三', '13800001001', NULL, NULL, '2026-04-14 23:01:11', '2026-04-14 23:01:11', NULL);
INSERT INTO `house` VALUES (2, 1, 1, 1, '1-102', 1, 2, 1, 85.00, '2室1厅', '南', 2, 1, 2, 2500.00, NULL, 2, '李四', '13800001002', NULL, NULL, '2026-04-14 23:01:11', '2026-04-14 23:44:20', NULL);
INSERT INTO `house` VALUES (3, 1, 1, 1, '1-201', 2, 3, 2, 120.50, '3室2厅', '南', 3, 1, 3, NULL, 2800000.00, 3, '王五', '13800001004', NULL, NULL, '2026-04-14 23:01:11', '2026-04-14 23:44:20', NULL);
INSERT INTO `house` VALUES (4, 1, 1, 1, '1-202', 2, 2, 1, 85.00, '2室1厅', '北', 2, 1, 0, 2000.00, 1800000.00, NULL, NULL, NULL, NULL, NULL, '2026-04-14 23:01:11', '2026-04-14 23:32:57', NULL);
INSERT INTO `house` VALUES (5, 1, 1, 1, '1-301', 3, 3, 2, 120.50, '3室2厅', '南', 4, 1, 1, NULL, NULL, 4, '赵六', '13800001006', NULL, NULL, '2026-04-14 23:01:11', '2026-04-14 23:01:11', NULL);
INSERT INTO `house` VALUES (6, 1, 1, 1, '1-302', 3, 2, 1, 85.00, '2室1厅', '北', 2, 1, 1, NULL, NULL, 5, '钱七', '13800001008', NULL, NULL, '2026-04-14 23:01:11', '2026-04-14 23:01:11', NULL);
INSERT INTO `house` VALUES (7, 1, 1, 1, '1-401', 4, 4, 2, 150.00, '4室2厅', '南', 4, 1, 2, 3500.00, NULL, 6, '孙八', '13800001009', NULL, NULL, '2026-04-14 23:01:11', '2026-04-14 23:44:21', NULL);
INSERT INTO `house` VALUES (8, 1, 1, 1, '1-402', 4, 2, 1, 85.00, '2室1厅', '北', 1, 1, 0, 1800.00, 1500000.00, NULL, NULL, NULL, NULL, NULL, '2026-04-14 23:01:11', '2026-04-14 23:32:57', NULL);
INSERT INTO `house` VALUES (9, 2, 1, 1, '2-101', 1, 2, 1, 90.00, '2室1厅', '南', 2, 1, 1, NULL, NULL, 7, '周九', '13800001011', NULL, NULL, '2026-04-14 23:01:11', '2026-04-14 23:01:11', NULL);
INSERT INTO `house` VALUES (10, 2, 1, 1, '2-102', 1, 2, 1, 90.00, '2室1厅', '北', 2, 1, 3, NULL, 2000000.00, 8, '吴十', '13800001012', NULL, NULL, '2026-04-14 23:01:11', '2026-04-14 23:44:21', NULL);
INSERT INTO `house` VALUES (11, 2, 1, 1, '2-201', 2, 3, 2, 130.00, '3室2厅', '南', 3, 1, 1, NULL, NULL, 9, '郑十一', '13800001013', NULL, NULL, '2026-04-14 23:01:11', '2026-04-14 23:01:11', NULL);
INSERT INTO `house` VALUES (12, 2, 1, 1, '2-202', 2, 2, 1, 90.00, '2室1厅', '北', 2, 1, 0, 2200.00, 2000000.00, NULL, NULL, NULL, NULL, NULL, '2026-04-14 23:01:11', '2026-04-14 23:32:57', NULL);
INSERT INTO `house` VALUES (13, 3, 1, 1, '3-101', 5, 3, 1, 145.00, '3室1厅', '南', 2, 1, 3, NULL, NULL, NULL, '李四', NULL, NULL, NULL, '2026-04-14 23:15:49', '2026-04-14 23:15:49', NULL);
INSERT INTO `house` VALUES (16, 6, 2, 1, '3-501', 5, 3, 1, 145.00, '3室1厅', '南', 2, 1, 3, NULL, NULL, NULL, '李四', NULL, NULL, NULL, '2026-04-14 23:24:23', '2026-04-14 23:38:50', NULL);

-- ----------------------------
-- Table structure for house_rental
-- ----------------------------
DROP TABLE IF EXISTS `house_rental`;
CREATE TABLE `house_rental`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `contract_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '合同编号',
  `house_id` bigint NOT NULL COMMENT '房屋ID',
  `house_no` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '房屋编号',
  `community_id` bigint NOT NULL COMMENT '社区ID',
  `community_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '社区名称',
  `customer_id` bigint NOT NULL COMMENT '客户ID',
  `customer_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '客户姓名',
  `customer_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '客户电话',
  `deal_type` tinyint NOT NULL COMMENT '交易类型: 1-租赁 2-购买',
  `months` int NULL DEFAULT NULL COMMENT '租赁月数',
  `start_date` date NULL DEFAULT NULL COMMENT '开始日期(租赁)',
  `end_date` date NULL DEFAULT NULL COMMENT '结束日期(租赁)',
  `deal_price` decimal(10, 2) NOT NULL COMMENT '成交价格',
  `payment_method` tinyint NULL DEFAULT NULL COMMENT '付款方式: 1-全款 2-分期 3-月付',
  `payment_status` tinyint NULL DEFAULT 0 COMMENT '付款状态: 0-未支付 1-部分支付 2-已付清',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态: 0-待审核 1-生效中 2-已完成 3-已取消 4-已拒绝',
  `admin_id` bigint NULL DEFAULT NULL COMMENT '办理管理员ID',
  `admin_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '办理管理员姓名',
  `contract_file` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '合同文件路径',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_contract_no`(`contract_no` ASC) USING BTREE,
  INDEX `idx_house_id`(`house_id` ASC) USING BTREE,
  INDEX `idx_customer_id`(`customer_id` ASC) USING BTREE,
  INDEX `idx_community_id`(`community_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '房屋租买记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of house_rental
-- ----------------------------
INSERT INTO `house_rental` VALUES (1, 'HR202306001', 2, '1-102', 1, '阳光花园社区', 2, '李四', '13800001002', 1, 12, '2023-06-01', '2024-06-01', 24000.00, 3, 2, 1, 10, '管理员', NULL, '年租合同', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `house_rental` VALUES (2, 'HR202306002', 4, '1-202', 1, '阳光花园社区', 1, '张三', '13800001001', 1, 6, '2023-06-15', '2023-12-15', 15000.00, 1, 2, 1, 10, '管理员', NULL, '短期租赁', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `house_rental` VALUES (3, 'HR202307001', 12, '2-202', 1, '阳光花园社区', 9, '郑十一', '13800001013', 2, NULL, NULL, NULL, 2800000.00, 1, 2, 1, 10, '管理员', NULL, '全款购房', '2026-04-14 23:01:11', '2026-04-14 23:01:11');

-- ----------------------------
-- Table structure for identity_application
-- ----------------------------
DROP TABLE IF EXISTS `identity_application`;
CREATE TABLE `identity_application`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `application_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '申请编号',
  `customer_id` bigint NOT NULL COMMENT '申请人ID',
  `customer_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '申请人姓名',
  `customer_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '申请人电话',
  `application_type` int NOT NULL COMMENT '申请类型（1=居民申请，2=物业人员申请）',
  `target_role` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '目标角色（居民/物业角色名称）',
  `role_id` bigint NULL DEFAULT NULL COMMENT '物业角色ID（申请物业时填写）',
  `house_id` bigint NULL DEFAULT NULL COMMENT '房屋ID（居民申请时填写）',
  `community_id` bigint NULL DEFAULT NULL COMMENT '小区ID',
  `resident_info` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '居民信息JSON（姓名、性别、身份证、与户主关系等）',
  `work_experience` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '工作经验（物业申请时填写）',
  `status` int NULL DEFAULT 0 COMMENT '状态（0=待审核，1=已通过，2=已拒绝）',
  `admin_id` bigint NULL DEFAULT NULL COMMENT '审核人ID',
  `admin_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '审核人姓名',
  `reject_reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '拒绝原因',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_application_no`(`application_no` ASC) USING BTREE,
  INDEX `idx_customer_id`(`customer_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_application_type`(`application_type` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '身份申请表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of identity_application
-- ----------------------------

-- ----------------------------
-- Table structure for merchant
-- ----------------------------
DROP TABLE IF EXISTS `merchant`;
CREATE TABLE `merchant`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '商户ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '商户名称',
  `category_id` bigint NOT NULL COMMENT '服务分类ID',
  `contact_person` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系电话',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '商户地址',
  `longitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '经度',
  `latitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '纬度',
  `business_hours` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '营业时间',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '商户简介',
  `images` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '图片(JSON数组)',
  `logo` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '商户logo',
  `rating` decimal(2, 1) NULL DEFAULT 5.0 COMMENT '评分',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态: 0-停用 1-营业中',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_category_id`(`category_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  CONSTRAINT `fk_merchant_category` FOREIGN KEY (`category_id`) REFERENCES `service_category` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 27 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商户信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of merchant
-- ----------------------------
INSERT INTO `merchant` VALUES (1, '老北京炸酱面馆', 1, '张老板', '13800001001', '阳光花园小区底商A102', 116.482345, 39.912345, '08:00-21:00', '正宗老北京炸酱面，传承百年工艺，味道地道，分量足，价格实惠。', '[\"https://example.com/img/merchant1-1.jpg\",\"https://example.com/img/merchant1-2.jpg\"]', 'https://example.com/logo/zhajiang.png', 4.8, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (2, '川味轩火锅', 1, '李经理', '13800001002', '阳光大道88号', 116.483456, 39.913456, '11:00-23:00', '地道川味火锅，麻辣鲜香，食材新鲜，环境优雅，服务周到。', '[\"https://example.com/img/merchant2-1.jpg\"]', 'https://example.com/logo/hotpot.png', 4.9, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (3, '星巴克咖啡', 1, '王店长', '13800001003', '阳光商业广场1层', 116.484567, 39.914567, '07:00-22:00', '全球知名连锁咖啡品牌，提供优质咖啡饮品和轻食，环境舒适。', '[\"https://example.com/img/merchant3-1.jpg\"]', 'https://example.com/logo/starbucks.png', 4.7, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (4, '小肥羊烧烤', 1, '赵老板', '13800001004', '碧水路168号', 116.485678, 39.915678, '17:00-02:00', '正宗内蒙古风味烧烤，羊肉新鲜，炭火烤制，配以秘制蘸料。', '[\"https://example.com/img/merchant4-1.jpg\"]', 'https://example.com/logo/barbecue.png', 4.6, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (5, '麦当劳快餐', 1, '钱经理', '13800001005', '阳光花园西门', 116.481234, 39.911234, '06:00-24:00', '国际知名快餐品牌，汉堡、薯条、炸鸡等经典美食，快捷便利。', '[\"https://example.com/img/merchant5-1.jpg\"]', 'https://example.com/logo/mcdonalds.png', 4.5, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (6, '阳光便利店', 2, '孙店长', '13800002001', '阳光花园小区底商B201', 116.482567, 39.912567, '07:00-23:00', '24小时便利店，日用品、零食、饮料一应俱全，送货上门服务。', '[\"https://example.com/img/merchant6-1.jpg\"]', 'https://example.com/logo/convenience.png', 4.4, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (7, '蓝天洗衣店', 2, '周老板', '13800002002', '阳光大道156号', 116.483678, 39.913678, '08:00-20:00', '专业干洗、水洗服务，衣物护理、修补、熨烫，品质保证。', '[\"https://example.com/img/merchant7-1.jpg\"]', 'https://example.com/logo/laundry.png', 4.6, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (8, '快递驿站', 2, '吴站长', '13800002003', '阳光花园小区南门', 116.484789, 39.914789, '09:00-21:00', '快递收发、代寄服务，包裹临时寄存，上门取件服务。', '[\"https://example.com/img/merchant8-1.jpg\"]', 'https://example.com/logo/express.png', 4.3, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (9, '家电维修中心', 2, '郑师傅', '13800002004', '碧水路88号', 116.485890, 39.915890, '08:30-18:00', '专业家电维修：空调、冰箱、洗衣机、电视等，上门服务。', '[\"https://example.com/img/merchant9-1.jpg\"]', 'https://example.com/logo/repair.png', 4.7, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (10, '阳光社区卫生站', 3, '陈医生', '13800003001', '阳光花园小区C栋1层', 116.482789, 39.912789, '08:00-18:00', '社区卫生服务站，提供基本医疗、预防保健、健康咨询服务。', '[\"https://example.com/img/merchant10-1.jpg\"]', 'https://example.com/logo/clinic.png', 4.8, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (11, '同仁堂药店', 3, '黄药师', '13800003002', '阳光商业广场B栋', 116.483890, 39.913890, '08:00-22:00', '百年老字号药店，中西成药、保健品、医疗器械齐全。', '[\"https://example.com/img/merchant11-1.jpg\"]', 'https://example.com/logo/pharmacy.png', 4.9, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (12, '康复理疗馆', 3, '林师傅', '13800003003', '阳光大道200号', 116.484901, 39.914901, '09:00-21:00', '中医推拿、针灸理疗、艾灸拔罐，专业调理颈肩腰腿痛。', '[\"https://example.com/img/merchant12-1.jpg\"]', 'https://example.com/logo/massage.png', 4.6, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (13, '阳光英语培训中心', 4, '何校长', '13800004001', '阳光大厦5层', 116.482901, 39.912901, '09:00-21:00', '专业英语培训机构，少儿英语、成人英语、雅思托福培训。', '[\"https://example.com/img/merchant13-1.jpg\"]', 'https://example.com/logo/english.png', 4.7, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (14, '启航美术培训', 4, '徐老师', '13800004002', '碧水路256号', 116.483012, 39.913012, '09:00-18:00', '少儿美术培训，素描、水彩、油画、国画，培养艺术兴趣。', '[\"https://example.com/img/merchant14-1.jpg\"]', 'https://example.com/logo/art.png', 4.8, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (15, '小天鹅舞蹈学校', 4, '马老师', '13800004003', '阳光花园会所2层', 116.484123, 39.914123, '10:00-20:00', '专业舞蹈培训，芭蕾、民族舞、拉丁舞、街舞，考级培训。', '[\"https://example.com/img/merchant15-1.jpg\"]', 'https://example.com/logo/dance.png', 4.6, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (16, '阳光健身俱乐部', 5, '刘教练', '13800005001', '阳光商业广场3层', 116.482234, 39.912234, '06:00-23:00', '高端健身房，器械齐全，瑜伽、动感单车、私教课程。', '[\"https://example.com/img/merchant16-1.jpg\"]', 'https://example.com/logo/gym.png', 4.7, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (17, '万达影城', 5, '张经理', '13800005002', '阳光万达广场5层', 116.483345, 39.913345, '09:00-24:00', '现代化影院，IMAX巨幕厅，杜比全景声，舒适观影体验。', '[\"https://example.com/img/merchant17-1.jpg\"]', 'https://example.com/logo/cinema.png', 4.8, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (18, '欢乐KTV', 5, '王经理', '13800005003', '阳光花园商业街', 116.484456, 39.914456, '12:00-02:00', '量贩式KTV，包间宽敞，音响效果好，酒水小吃齐全。', '[\"https://example.com/img/merchant18-1.jpg\"]', 'https://example.com/logo/ktv.png', 4.5, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (19, '尚美理发店', 6, '李师傅', '13800006001', '阳光花园小区底商A201', 116.482345, 39.912345, '09:00-21:00', '专业美发沙龙，剪发、染发、烫发、造型设计，价格实惠。', '[\"https://example.com/img/merchant19-1.jpg\"]', 'https://example.com/logo/haircut.png', 4.6, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (20, '美丽人生美容院', 6, '张美容师', '13800006002', '阳光大道128号', 116.483456, 39.913456, '10:00-20:00', '高端美容会所，面部护理、身体SPA、抗衰养生，环境优雅。', '[\"https://example.com/img/merchant20-1.jpg\"]', 'https://example.com/logo/beauty.png', 4.8, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (21, '美甲小屋', 6, '王店长', '13800006003', '阳光花园商业街', 116.484567, 39.914567, '10:00-20:00', '专业美甲服务，指甲彩绘、水晶甲、光疗甲，款式多样。', '[\"https://example.com/img/merchant21-1.jpg\"]', 'https://example.com/logo/nail.png', 4.5, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (22, '阳光家政服务', 7, '刘阿姨', '13800007001', '阳光花园小区物业中心', 116.482456, 39.912456, '08:00-18:00', '专业家政服务，保洁、钟点工、月嫂、育婴师，信誉保障。', '[\"https://example.com/img/merchant22-1.jpg\"]', 'https://example.com/logo/housekeeping.png', 4.7, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (23, '绿城物业公司', 7, '陈经理', '13800007002', '碧水路188号', 116.483567, 39.913567, '08:00-17:00', '专业物业保洁，小区清洁、装修保洁、开荒保洁，价格合理。', '[\"https://example.com/img/merchant23-1.jpg\"]', 'https://example.com/logo/property.png', 4.4, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (24, '阳光洗车行', 8, '赵老板', '13800008001', '阳光花园西门停车场', 116.482567, 39.912567, '08:00-19:00', '专业汽车清洗，普通洗车、精洗、打蜡、内饰清洁。', '[\"https://example.com/img/merchant24-1.jpg\"]', 'https://example.com/logo/carwash.png', 4.5, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (25, '中石化加油站', 8, '钱站长', '13800008002', '阳光大道1000号', 116.483678, 39.913678, '00:00-24:00', '中国石化加油站，92#、95#、98#汽油，柴油，便利店。', '[\"https://example.com/img/merchant25-1.jpg\"]', 'https://example.com/logo/gas.png', 4.6, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `merchant` VALUES (26, '车友汽修店', 8, '孙师傅', '13800008003', '碧水路320号', 116.484789, 39.914789, '08:30-18:00', '专业汽车维修，保养、钣金喷漆、轮胎服务，配件齐全。', '[\"https://example.com/img/merchant26-1.jpg\"]', 'https://example.com/logo/autorepair.png', 4.7, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');

-- ----------------------------
-- Table structure for notice
-- ----------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '公告标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '公告内容',
  `notice_type` tinyint NULL DEFAULT 1 COMMENT '公告类型: 1-通知 2-公告 3-紧急通知 4-活动通知',
  `publish_time` datetime NULL DEFAULT NULL COMMENT '发布时间',
  `expire_time` datetime NULL DEFAULT NULL COMMENT '过期时间',
  `is_top` tinyint NULL DEFAULT 0 COMMENT '是否置顶: 0-否 1-是',
  `target_type` tinyint NULL DEFAULT 0 COMMENT '目标类型: 0-全部 1-指定社区 2-指定用户',
  `target_ids` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '目标ID列表(JSON数组)',
  `read_count` int NULL DEFAULT 0 COMMENT '阅读次数',
  `cover_image` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '封面图片',
  `attachments` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '附件(JSON数组)',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态: 0-草稿 1-已发布 2-已撤回',
  `admin_id` bigint NULL DEFAULT NULL COMMENT '发布管理员ID',
  `admin_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '发布管理员姓名',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_publish_time`(`publish_time` ASC) USING BTREE,
  INDEX `idx_admin_id`(`admin_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '通知公告表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notice
-- ----------------------------
INSERT INTO `notice` VALUES (1, '关于小区电梯维护的通知', '各位业主：\n\n为确保电梯安全运行，计划于2023年6月15日-16日对1号楼电梯进行年度维护保养，届时电梯将暂停使用。\n\n维护时间：\n- 6月15日：1单元电梯维护\n- 6月16日：2单元、3单元电梯维护\n\n请业主提前安排出行，给您带来不便敬请谅解。\n\n阳光物业', 1, '2023-06-10 09:00:00', '2023-06-20 00:00:00', 1, 0, NULL, 156, '/images/notice/elevator.jpg', NULL, 1, 10, '管理员', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `notice` VALUES (2, '端午节放假通知', '各位业主：\n\n端午节假期即将到来，物业服务中心放假安排如下：\n\n放假时间：6月22日-6月24日\n\n假期期间，物业值班电话：010-88888889，如有紧急情况请拨打值班电话。\n\n祝大家端午安康！\n\n阳光物业', 1, '2023-06-18 10:00:00', '2023-06-25 00:00:00', 0, 0, NULL, 89, NULL, NULL, 1, 10, '管理员', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `notice` VALUES (3, '紧急停水通知', '各位业主：\n\n因市政管网维修，小区将于明日(6月20日)上午9:00-12:00停水，请提前做好储水准备。\n\n给您带来不便，敬请谅解。\n\n阳光物业', 3, '2023-06-19 16:00:00', '2023-06-21 00:00:00', 1, 0, NULL, 234, NULL, NULL, 1, 10, '管理员', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `notice` VALUES (4, '社区夏季亲子活动报名通知', '各位业主：\n\n为丰富社区文化生活，物业将举办\"欢乐夏日\"亲子活动，欢迎报名参加！\n\n活动时间：7月15日 9:00-12:00\n活动地点：社区中心广场\n活动内容：亲子游戏、手工DIY、趣味竞赛\n报名方式：物业前台或电话报名\n报名截止：7月10日\n\n名额有限，先到先得！', 4, '2023-06-25 09:00:00', '2023-07-15 00:00:00', 0, 0, NULL, 67, '/images/notice/activity.jpg', '[\"/files/notice/报名表.docx\"]', 1, 10, '管理员', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `notice` VALUES (5, '小区车位管理规定公告', '各位业主：\n\n为进一步规范小区停车秩序，现将车位管理规定公告如下：\n\n1. 所有车辆须停放在指定车位，禁止占用消防通道\n2. 外来车辆进入小区需登记，临时停放不超过2小时\n3. 禁止在车位上堆放杂物\n4. 违规停放将按相关规定处理\n\n请广大业主自觉遵守，共同维护小区停车秩序。\n\n阳光物业', 2, '2023-07-01 09:00:00', '2023-12-31 00:00:00', 0, 0, NULL, 45, NULL, '[\"/files/notice/车位管理规定.pdf\"]', 1, 10, '管理员', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `notice` VALUES (6, '关于开展业主满意度调查的通知', '各位业主：\n\n为提升物业服务质量，现开展业主满意度调查，请您抽出几分钟时间填写问卷。\n\n调查时间：6月1日-6月30日\n参与方式：点击社区公众号\"物业服务\"-\"满意度调查\"参与\n\n感谢您的支持与配合！\n\n阳光物业', 1, '2023-05-30 10:00:00', '2023-06-30 00:00:00', 0, 0, NULL, 78, NULL, NULL, 1, 10, '管理员', '2026-04-14 23:01:11', '2026-04-14 23:01:11');

-- ----------------------------
-- Table structure for notice_read
-- ----------------------------
DROP TABLE IF EXISTS `notice_read`;
CREATE TABLE `notice_read`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `notice_id` bigint NOT NULL COMMENT '公告ID',
  `customer_id` bigint NOT NULL COMMENT '客户ID',
  `read_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '阅读时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_notice_customer`(`notice_id` ASC, `customer_id` ASC) USING BTREE,
  INDEX `idx_customer_id`(`customer_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 20 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '公告阅读记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notice_read
-- ----------------------------
INSERT INTO `notice_read` VALUES (1, 1, 1, '2023-06-10 10:00:00');
INSERT INTO `notice_read` VALUES (2, 1, 3, '2023-06-10 11:00:00');
INSERT INTO `notice_read` VALUES (3, 1, 4, '2023-06-10 14:00:00');
INSERT INTO `notice_read` VALUES (4, 1, 5, '2023-06-11 09:00:00');
INSERT INTO `notice_read` VALUES (5, 1, 6, '2023-06-11 10:00:00');
INSERT INTO `notice_read` VALUES (6, 2, 1, '2023-06-18 12:00:00');
INSERT INTO `notice_read` VALUES (7, 2, 3, '2023-06-18 15:00:00');
INSERT INTO `notice_read` VALUES (8, 3, 1, '2023-06-19 17:00:00');
INSERT INTO `notice_read` VALUES (9, 3, 3, '2023-06-19 17:30:00');
INSERT INTO `notice_read` VALUES (10, 3, 4, '2023-06-19 18:00:00');
INSERT INTO `notice_read` VALUES (11, 3, 5, '2023-06-19 18:30:00');
INSERT INTO `notice_read` VALUES (12, 3, 6, '2023-06-19 19:00:00');
INSERT INTO `notice_read` VALUES (13, 3, 7, '2023-06-19 19:30:00');
INSERT INTO `notice_read` VALUES (14, 3, 8, '2023-06-19 20:00:00');
INSERT INTO `notice_read` VALUES (15, 4, 1, '2023-06-26 09:00:00');
INSERT INTO `notice_read` VALUES (16, 4, 3, '2023-06-26 10:00:00');
INSERT INTO `notice_read` VALUES (17, 5, 1, '2023-07-01 10:00:00');
INSERT INTO `notice_read` VALUES (18, 5, 3, '2023-07-01 11:00:00');
INSERT INTO `notice_read` VALUES (19, 5, 4, '2023-07-02 09:00:00');

-- ----------------------------
-- Table structure for parking_payment
-- ----------------------------
DROP TABLE IF EXISTS `parking_payment`;
CREATE TABLE `parking_payment`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '付款记录ID',
  `parking_rental_id` bigint NOT NULL COMMENT '车位租买记录ID',
  `payment_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '付款单号',
  `payment_amount` decimal(10, 2) NOT NULL COMMENT '付款金额',
  `payment_type` tinyint NOT NULL COMMENT '付款类型: 1-一次性付款 2-月付 3-季付 4-年付',
  `payment_time` datetime NULL DEFAULT NULL COMMENT '付款时间',
  `payment_method` tinyint NULL DEFAULT NULL COMMENT '支付方式: 1-现金 2-银行卡 3-微信 4-支付宝',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态: 0-待支付 1-已支付 2-已退款',
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_payment_no`(`payment_no` ASC) USING BTREE,
  INDEX `idx_rental_id`(`parking_rental_id` ASC) USING BTREE,
  CONSTRAINT `fk_parking_payment_rental` FOREIGN KEY (`parking_rental_id`) REFERENCES `parking_rental` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '车位付款记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of parking_payment
-- ----------------------------
INSERT INTO `parking_payment` VALUES (1, 1, 'PAY202301001', 6000.00, 4, '2023-01-05 10:00:00', 3, 1, '微信支付年租金', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `parking_payment` VALUES (2, 2, 'PAY202302001', 280000.00, 1, '2023-02-10 14:30:00', 1, 1, '现金全款', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `parking_payment` VALUES (3, 3, 'PAY202303001', 50000.00, 1, '2023-03-01 09:00:00', 2, 1, '首付', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `parking_payment` VALUES (4, 3, 'PAY202303002', 50000.00, 2, '2023-06-01 09:00:00', 2, 1, '第一期分期', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `parking_payment` VALUES (5, 3, 'PAY202303003', 50000.00, 2, '2023-09-01 09:00:00', 2, 1, '第二期分期', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `parking_payment` VALUES (6, 4, 'PAY202304001', 3000.00, 4, '2023-04-02 11:00:00', 4, 1, '支付宝支付', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `parking_payment` VALUES (7, 5, 'PAY202305001', 150000.00, 1, '2023-05-15 15:00:00', 2, 1, '银行卡转账', '2026-04-14 23:01:11', '2026-04-14 23:01:11');

-- ----------------------------
-- Table structure for parking_rental
-- ----------------------------
DROP TABLE IF EXISTS `parking_rental`;
CREATE TABLE `parking_rental`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `contract_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '合同编号',
  `space_id` bigint NOT NULL COMMENT '车位ID',
  `space_no` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '车位编号',
  `customer_id` bigint NOT NULL COMMENT '客户ID',
  `customer_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '客户姓名',
  `customer_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '客户电话',
  `community_id` bigint NULL DEFAULT NULL COMMENT '社区ID',
  `community_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '社区名称',
  `deal_type` tinyint NOT NULL COMMENT '交易类型: 1-租赁 2-购买',
  `start_date` date NULL DEFAULT NULL COMMENT '开始日期(租赁)',
  `end_date` date NULL DEFAULT NULL COMMENT '结束日期(租赁)',
  `deal_price` decimal(10, 2) NOT NULL COMMENT '成交价格',
  `payment_method` tinyint NULL DEFAULT NULL COMMENT '付款方式: 1-全款 2-分期 3-月付',
  `payment_status` tinyint NULL DEFAULT 0 COMMENT '付款状态: 0-未支付 1-部分支付 2-已付清',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态: 0-待审核 1-生效中 2-已完成 3-已取消',
  `admin_id` bigint NULL DEFAULT NULL COMMENT '办理管理员ID',
  `admin_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '办理管理员姓名',
  `contract_file` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '合同文件路径',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `application_id` bigint NULL DEFAULT NULL COMMENT '关联申请表ID',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_contract_no`(`contract_no` ASC) USING BTREE,
  INDEX `idx_space_id`(`space_id` ASC) USING BTREE,
  INDEX `idx_customer_id`(`customer_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '车位租买记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of parking_rental
-- ----------------------------
INSERT INTO `parking_rental` VALUES (1, 'HT202301001', 2, 'A-002', 1, '张三', '13800001001', 1, '阳光花园社区', 1, '2023-01-01', '2024-01-01', 6000.00, 3, 2, 1, 10, '管理员', '/contracts/HT202301001.pdf', '年租', '2026-04-14 23:01:11', '2026-04-17 18:03:14', NULL);
INSERT INTO `parking_rental` VALUES (2, 'HT202302001', 3, 'A-003', 3, '王五', '13800001004', 1, '阳光花园社区', 2, NULL, NULL, 280000.00, 1, 2, 1, 10, '管理员', '/contracts/HT202302001.pdf', '全款购买', '2026-04-14 23:01:11', '2026-04-17 18:03:14', NULL);
INSERT INTO `parking_rental` VALUES (3, 'HT202303001', 6, 'B-001', 4, '赵六', '13800001006', 1, '阳光花园社区', 2, NULL, NULL, 150000.00, 2, 1, 1, 10, '管理员', '/contracts/HT202303001.pdf', '分期购买', '2026-04-14 23:01:11', '2026-04-17 18:03:14', NULL);
INSERT INTO `parking_rental` VALUES (4, 'HT202304001', 7, 'B-002', 6, '孙八', '13800001009', 1, '阳光花园社区', 1, '2023-04-01', '2023-10-01', 3000.00, 3, 2, 2, 10, '管理员', '/contracts/HT202304001.pdf', '半年租', '2026-04-14 23:01:11', '2026-04-17 18:03:14', NULL);
INSERT INTO `parking_rental` VALUES (5, 'HT202305001', 10, 'B-005', 7, '周九', '13800001011', 1, '阳光花园社区', 2, NULL, NULL, 150000.00, 1, 2, 1, 10, '管理员', '/contracts/HT202305001.pdf', '全款购买', '2026-04-14 23:01:11', '2026-04-17 18:03:14', NULL);

-- ----------------------------
-- Table structure for parking_space
-- ----------------------------
DROP TABLE IF EXISTS `parking_space`;
CREATE TABLE `parking_space`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '车位ID',
  `space_no` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '车位编号',
  `area_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '区域编码',
  `area_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '区域名称',
  `floor` int NULL DEFAULT NULL COMMENT '所在楼层',
  `space_type` tinyint NULL DEFAULT 1 COMMENT '车位类型: 1-普通车位 2-子母车位 3-加宽车位',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态: 0-空闲 1-已租 2-已售 3-维护中',
  `owner_id` bigint NULL DEFAULT NULL COMMENT '业主ID',
  `owner_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '业主姓名',
  `owner_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '业主电话',
  `price` decimal(10, 2) NULL DEFAULT NULL COMMENT '销售价格',
  `rent_price` decimal(10, 2) NULL DEFAULT NULL COMMENT '租赁价格(月)',
  `area_size` decimal(10, 2) NULL DEFAULT NULL COMMENT '车位面积(平方米)',
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_space_no`(`space_no` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_owner_id`(`owner_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '车位信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of parking_space
-- ----------------------------
INSERT INTO `parking_space` VALUES (1, 'A-001', 'A区', '地下停车场A区', -1, 1, 0, NULL, NULL, NULL, 150000.00, 500.00, 15.00, '标准车位', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `parking_space` VALUES (2, 'A-002', 'A区', '地下停车场A区', -1, 1, 1, 1, '张三', '13800001001', 150000.00, 500.00, 15.00, '已出租', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `parking_space` VALUES (3, 'A-003', 'A区', '地下停车场A区', -1, 2, 2, 3, '王五', '13800001004', 280000.00, 800.00, 22.00, '子母车位-已售', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `parking_space` VALUES (4, 'A-004', 'A区', '地下停车场A区', -1, 1, 0, NULL, NULL, NULL, 150000.00, 500.00, 15.00, NULL, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `parking_space` VALUES (5, 'A-005', 'A区', '地下停车场A区', -1, 3, 0, NULL, NULL, NULL, 180000.00, 600.00, 18.00, '加宽车位', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `parking_space` VALUES (6, 'B-001', 'B区', '地下停车场B区', -2, 1, 2, 4, '赵六', '13800001006', 150000.00, 500.00, 15.00, '已售', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `parking_space` VALUES (7, 'B-002', 'B区', '地下停车场B区', -2, 1, 1, 6, '孙八', '13800001009', 150000.00, 500.00, 15.00, '已出租', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `parking_space` VALUES (8, 'B-003', 'B区', '地下停车场B区', -2, 1, 0, NULL, NULL, NULL, 150000.00, 500.00, 15.00, NULL, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `parking_space` VALUES (9, 'B-004', 'B区', '地下停车场B区', -2, 2, 3, NULL, NULL, NULL, 280000.00, 800.00, 22.00, '维护中', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `parking_space` VALUES (10, 'B-005', 'B区', '地下停车场B区', -2, 1, 2, 7, '周九', '13800001011', 150000.00, 500.00, 15.00, '已售', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `parking_space` VALUES (11, 'C-001', 'C区', '地面停车场', 1, 1, 0, NULL, NULL, NULL, 100000.00, 300.00, 12.00, '地面车位', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `parking_space` VALUES (12, 'C-002', 'C区', '地面停车场', 1, 1, 0, NULL, NULL, NULL, 100000.00, 300.00, 12.00, NULL, '2026-04-14 23:01:11', '2026-04-14 23:01:11');

-- ----------------------------
-- Table structure for repair_order
-- ----------------------------
DROP TABLE IF EXISTS `repair_order`;
CREATE TABLE `repair_order`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '工单ID',
  `order_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '工单编号',
  `customer_id` bigint NOT NULL COMMENT '报修客户ID',
  `customer_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '报修人姓名',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '联系电话',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '报修地址',
  `house_id` bigint NULL DEFAULT NULL COMMENT '房屋ID',
  `parking_space_id` bigint NULL DEFAULT NULL COMMENT '车位ID',
  `repair_type` tinyint NOT NULL COMMENT '报修类型: 1-水电维修 2-门窗维修 3-公共设施 4-其他',
  `repair_content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '报修内容描述',
  `images` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '图片地址(JSON数组)',
  `urgency_level` tinyint NULL DEFAULT 1 COMMENT '紧急程度: 1-一般 2-紧急 3-非常紧急',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态: 0-待处理 1-处理中 2-已完成 3-已关闭 4-已取消',
  `assignee_id` bigint NULL DEFAULT NULL COMMENT '指派维修人员ID',
  `assignee_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '维修人员姓名',
  `assign_time` datetime NULL DEFAULT NULL COMMENT '指派时间',
  `complete_time` datetime NULL DEFAULT NULL COMMENT '完成时间',
  `repair_result` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '维修结果说明',
  `feedback` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '用户反馈',
  `rating` tinyint NULL DEFAULT NULL COMMENT '用户评分: 1-5分',
  `admin_id` bigint NULL DEFAULT NULL COMMENT '处理管理员ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_no`(`order_no` ASC) USING BTREE,
  INDEX `idx_customer_id`(`customer_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '报修工单表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of repair_order
-- ----------------------------
INSERT INTO `repair_order` VALUES (1, 'RO202306001', 1, '张三', '13800001001', '阳光花园社区1号楼1单元101室', NULL, NULL, 1, '厨房水管漏水，水压过大导致接头处渗水', '[\"/images/repair/1.jpg\", \"/images/repair/2.jpg\"]', 2, 2, 100, '李师傅', '2023-06-10 09:00:00', '2023-06-10 15:00:00', '更换水管接头，已修复', '维修及时，服务态度好', 5, 10, '2023-06-10 08:30:00', '2026-04-14 23:01:11');
INSERT INTO `repair_order` VALUES (2, 'RO202306002', 3, '王五', '13800001004', '阳光花园社区1号楼1单元301室', NULL, NULL, 2, '阳台窗户锁扣损坏，无法正常关闭', '[\"/images/repair/3.jpg\"]', 1, 2, 101, '张师傅', '2023-06-12 10:00:00', '2023-06-12 16:00:00', '更换窗户锁扣，调试正常', '满意', 4, 10, '2023-06-12 09:00:00', '2026-04-14 23:01:11');
INSERT INTO `repair_order` VALUES (3, 'RO202306003', 4, '赵六', '13800001006', '阳光花园社区1号楼1单元401室', NULL, NULL, 3, '楼道灯不亮，影响夜间出行', NULL, 2, 1, 102, '王师傅', '2023-06-15 08:00:00', NULL, NULL, NULL, NULL, 10, '2023-06-15 07:30:00', '2026-04-14 23:01:11');
INSERT INTO `repair_order` VALUES (4, 'RO202306004', 6, '孙八', '13800001009', '阳光花园社区1号楼1单元401室', NULL, NULL, 4, '门口对讲机无法正常使用', '[\"/images/repair/4.jpg\"]', 1, 0, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 10, '2023-06-18 14:00:00', '2026-04-14 23:01:11');
INSERT INTO `repair_order` VALUES (5, 'RO202306005', 5, '钱七', '13800001008', '阳光花园社区1号楼1单元302室', NULL, NULL, 1, '卫生间马桶堵塞', NULL, 3, 2, 100, '李师傅', '2023-06-20 08:00:00', '2023-06-20 10:00:00', '疏通马桶，已恢复正常', '处理速度快，非常满意', 5, 10, '2023-06-20 07:45:00', '2026-04-14 23:01:11');
INSERT INTO `repair_order` VALUES (6, 'RO202307001', 7, '周九', '13800001011', '阳光花园社区2号楼1单元101室', NULL, NULL, 1, '空调不制冷，需要加氟', '[\"/images/repair/5.jpg\"]', 1, 0, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 10, '2023-07-01 10:00:00', '2026-04-14 23:01:11');
INSERT INTO `repair_order` VALUES (7, 'RO202307002', 8, '吴十', '13800001012', '阳光花园社区2号楼1单元102室', NULL, NULL, 3, '小区门口道闸故障，影响车辆进出', NULL, 2, 3, NULL, NULL, NULL, NULL, '设施正常，无需维修', NULL, NULL, 10, '2023-07-03 16:00:00', '2026-04-14 23:01:11');

-- ----------------------------
-- Table structure for repair_order_log
-- ----------------------------
DROP TABLE IF EXISTS `repair_order_log`;
CREATE TABLE `repair_order_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `order_id` bigint NOT NULL COMMENT '工单ID',
  `operator_id` bigint NULL DEFAULT NULL COMMENT '操作人ID',
  `operator_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `operator_type` tinyint NOT NULL COMMENT '操作人类型: 1-客户 2-管理员 3-维修人员',
  `action` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '操作动作',
  `from_status` tinyint NULL DEFAULT NULL COMMENT '原状态',
  `to_status` tinyint NULL DEFAULT NULL COMMENT '新状态',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_order_id`(`order_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '工单流转记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of repair_order_log
-- ----------------------------
INSERT INTO `repair_order_log` VALUES (1, 1, 1, '张三', 1, '提交工单', NULL, 0, '用户提交报修申请', '2023-06-10 08:30:00');
INSERT INTO `repair_order_log` VALUES (2, 1, 10, '管理员', 2, '派单', 0, 1, '指派给李师傅', '2023-06-10 09:00:00');
INSERT INTO `repair_order_log` VALUES (3, 1, 100, '李师傅', 3, '接单', 1, 1, '已接单，准备上门维修', '2023-06-10 09:30:00');
INSERT INTO `repair_order_log` VALUES (4, 1, 100, '李师傅', 3, '完成维修', 1, 2, '维修完成', '2023-06-10 15:00:00');
INSERT INTO `repair_order_log` VALUES (5, 1, 1, '张三', 1, '评价', 2, 2, '用户评价：5星', '2023-06-10 16:00:00');
INSERT INTO `repair_order_log` VALUES (6, 2, 3, '王五', 1, '提交工单', NULL, 0, '用户提交报修申请', '2023-06-12 09:00:00');
INSERT INTO `repair_order_log` VALUES (7, 2, 10, '管理员', 2, '派单', 0, 1, '指派给张师傅', '2023-06-12 10:00:00');
INSERT INTO `repair_order_log` VALUES (8, 2, 101, '张师傅', 3, '完成维修', 1, 2, '更换锁扣完成', '2023-06-12 16:00:00');
INSERT INTO `repair_order_log` VALUES (9, 3, 4, '赵六', 1, '提交工单', NULL, 0, '楼道灯故障报修', '2023-06-15 07:30:00');
INSERT INTO `repair_order_log` VALUES (10, 3, 10, '管理员', 2, '派单', 0, 1, '指派给王师傅', '2023-06-15 08:00:00');
INSERT INTO `repair_order_log` VALUES (11, 5, 5, '钱七', 1, '提交工单', NULL, 0, '马桶堵塞紧急报修', '2023-06-20 07:45:00');
INSERT INTO `repair_order_log` VALUES (12, 5, 10, '管理员', 2, '派单', 0, 1, '紧急派单给李师傅', '2023-06-20 08:00:00');
INSERT INTO `repair_order_log` VALUES (13, 5, 100, '李师傅', 3, '完成维修', 1, 2, '疏通完成', '2023-06-20 10:00:00');
INSERT INTO `repair_order_log` VALUES (14, 7, 8, '吴十', 1, '提交工单', NULL, 0, '道闸故障', '2023-07-03 16:00:00');
INSERT INTO `repair_order_log` VALUES (15, 7, 10, '管理员', 2, '关闭工单', 0, 3, '核实后设施正常', '2023-07-03 17:00:00');

-- ----------------------------
-- Table structure for resident
-- ----------------------------
DROP TABLE IF EXISTS `resident`;
CREATE TABLE `resident`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '居民ID',
  `community_id` bigint NOT NULL COMMENT '社区ID',
  `house_id` bigint NULL DEFAULT NULL COMMENT '房屋ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '姓名',
  `gender` tinyint NULL DEFAULT 0 COMMENT '性别: 0-未知 1-男 2-女',
  `birth_date` date NULL DEFAULT NULL COMMENT '出生日期',
  `id_card` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '身份证号',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系电话',
  `resident_type` tinyint NULL DEFAULT 1 COMMENT '居住类型: 1-业主 2-租户 3-家属',
  `relation_to_owner` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '与业主关系',
  `move_in_date` date NULL DEFAULT NULL COMMENT '入住日期',
  `move_out_date` date NULL DEFAULT NULL COMMENT '搬出日期',
  `is_owner` tinyint NULL DEFAULT 0 COMMENT '是否为业主: 0-否 1-是',
  `emergency_contact` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '紧急联系人',
  `emergency_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '紧急联系电话',
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态: 0-迁出 1-居住中',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `customerId` bigint NULL DEFAULT NULL COMMENT '关联客户ID',
  `verifyStatus` int NULL DEFAULT 0 COMMENT '审核状态（0=待审核，1=已通过，2=已拒绝）',
  `applicationId` bigint NULL DEFAULT NULL COMMENT '关联申请表ID',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_id_card`(`id_card` ASC) USING BTREE,
  INDEX `idx_community_id`(`community_id` ASC) USING BTREE,
  INDEX `idx_house_id`(`house_id` ASC) USING BTREE,
  INDEX `idx_name`(`name` ASC) USING BTREE,
  INDEX `idx_customer_id`(`customerId` ASC) USING BTREE,
  INDEX `idx_verify_status`(`verifyStatus` ASC) USING BTREE,
  CONSTRAINT `fk_resident_community` FOREIGN KEY (`community_id`) REFERENCES `community` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_resident_house` FOREIGN KEY (`house_id`) REFERENCES `house` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '居民档案表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of resident
-- ----------------------------
INSERT INTO `resident` VALUES (1, 1, 1, '张三', 1, '1985-03-15', '110105198503150011', '13800001001', 1, '本人', '2019-01-01', NULL, 1, '张妻', '13800001002', '社区业委会成员', 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11', NULL, 0, NULL);
INSERT INTO `resident` VALUES (2, 1, 1, '李芳', 2, '1987-06-20', '110105198706200022', '13800001002', 3, '配偶', '2019-01-01', NULL, 0, '张三', '13800001001', '业主配偶', 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11', NULL, 0, NULL);
INSERT INTO `resident` VALUES (3, 1, 2, '李四', 1, '1990-08-10', '110105199008100033', '13800001003', 2, '租户', '2023-03-01', NULL, 0, '李父', '13900001003', '租房居住', 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11', NULL, 0, NULL);
INSERT INTO `resident` VALUES (4, 1, 3, '王五', 1, '1978-11-25', '110105197811250044', '13800001004', 1, '本人', '2019-06-01', NULL, 1, '王妻', '13800001005', NULL, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11', NULL, 0, NULL);
INSERT INTO `resident` VALUES (5, 1, 3, '王芳', 2, '1980-05-18', '110105198005180055', '13800001005', 3, '配偶', '2019-06-01', NULL, 0, '王五', '13800001004', NULL, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11', NULL, 0, NULL);
INSERT INTO `resident` VALUES (6, 1, 3, '王小明', 1, '2010-09-01', '110105201009010066', NULL, 3, '子女', '2019-06-01', NULL, 0, '王五', '13800001004', '学生', 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11', NULL, 0, NULL);
INSERT INTO `resident` VALUES (7, 1, 5, '赵六', 1, '1982-07-08', '110105198207080077', '13800001006', 1, '本人', '2020-01-01', NULL, 1, '赵妻', '13800001007', '退休教师', 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11', NULL, 0, NULL);
INSERT INTO `resident` VALUES (8, 1, 6, '钱七', 2, '1995-02-28', '110105199502280088', '13800001008', 1, '本人', '2021-03-01', NULL, 1, '钱母', '13900001008', '白领', 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11', NULL, 0, NULL);
INSERT INTO `resident` VALUES (9, 1, 7, '孙八', 1, '1975-12-10', '110105197512100099', '13800001009', 1, '本人', '2019-01-01', NULL, 1, '孙妻', '13800001010', '企业主', 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11', NULL, 0, NULL);
INSERT INTO `resident` VALUES (10, 1, 9, '周九', 1, '1988-04-22', '110105198804220101', '13800001011', 1, '本人', '2020-06-01', NULL, 1, '周父', '13900001011', NULL, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11', NULL, 0, NULL);
INSERT INTO `resident` VALUES (11, 1, 10, '吴十', 2, '1992-09-15', '110105199209150202', '13800001012', 1, '本人', '2021-01-01', NULL, 1, '吴母', '13900001012', '医生', 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11', NULL, 0, NULL);
INSERT INTO `resident` VALUES (12, 1, 11, '郑十一', 1, '1980-01-30', '110105198001300303', '13800001013', 1, '本人', '2019-09-01', NULL, 1, '郑妻', '13800001014', 'IT工程师', 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11', NULL, 0, NULL);

-- ----------------------------
-- Table structure for role
-- ----------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色名称',
  `role_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色编码',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '角色描述',
  `permissions` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '权限列表（JSON格式）',
  `repair_types` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '可处理的报修类型(逗号分隔，如1,6,7表示水电维修、电工、水暖工)',
  `status` int NULL DEFAULT 1 COMMENT '状态（0=禁用，1=启用）',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_code`(`role_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of role
-- ----------------------------
INSERT INTO `role` VALUES (1, '维修师傅', 'repair_worker', '负责社区设施维修工作', NULL, '1,6,7', 1, 1, '2026-04-17 16:49:08', '2026-04-17 16:49:08');
INSERT INTO `role` VALUES (2, '清洁工', 'cleaner', '负责社区环境卫生清洁', NULL, '5', 1, 2, '2026-04-17 16:49:08', '2026-04-17 16:49:08');
INSERT INTO `role` VALUES (3, '家政阿姨', 'housekeeper', '提供家政服务', NULL, NULL, 1, 3, '2026-04-17 16:49:08', '2026-04-17 16:49:08');
INSERT INTO `role` VALUES (4, '保安', 'security', '负责社区安全保障', NULL, NULL, 1, 4, '2026-04-17 16:49:08', '2026-04-17 16:49:08');
INSERT INTO `role` VALUES (5, '园丁', 'gardener', '负责社区绿化养护', NULL, NULL, 1, 5, '2026-04-17 16:49:08', '2026-04-17 16:49:08');
INSERT INTO `role` VALUES (6, '电工', 'electrician', '负责电路维修', NULL, '1,6', 1, 6, '2026-04-17 16:49:08', '2026-04-17 16:49:08');
INSERT INTO `role` VALUES (7, '水暖工', 'plumber', '负责水管维修', NULL, '1,7', 1, 7, '2026-04-17 16:49:08', '2026-04-17 16:49:08');

-- ----------------------------
-- Table structure for service_category
-- ----------------------------
DROP TABLE IF EXISTS `service_category`;
CREATE TABLE `service_category`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分类名称',
  `code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '分类编码',
  `icon` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '分类图标',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '分类描述',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态: 0-停用 1-启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_code`(`code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '服务分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of service_category
-- ----------------------------
INSERT INTO `service_category` VALUES (1, '餐饮美食', 'FOOD', '🍽️', 1, '各类餐厅、小吃、饮品店', 1, '2026-04-14 22:40:15', '2026-04-14 22:40:15');
INSERT INTO `service_category` VALUES (2, '生活服务', 'LIFE', '🏪', 2, '便利店、洗衣店、维修服务等', 1, '2026-04-14 22:40:15', '2026-04-14 22:40:15');
INSERT INTO `service_category` VALUES (3, '医疗健康', 'HEALTH', '🏥', 3, '医院、诊所、药店', 1, '2026-04-14 22:40:15', '2026-04-14 22:40:15');
INSERT INTO `service_category` VALUES (4, '教育培训', 'EDUCATION', '📚', 4, '培训学校、兴趣班', 1, '2026-04-14 22:40:15', '2026-04-14 22:40:15');
INSERT INTO `service_category` VALUES (5, '休闲娱乐', 'ENTERTAINMENT', '🎮', 5, '健身房、电影院、KTV', 1, '2026-04-14 22:40:15', '2026-04-14 22:40:15');
INSERT INTO `service_category` VALUES (6, '美容美发', 'BEAUTY', '💇', 6, '理发店、美容院、美甲店', 1, '2026-04-14 22:40:15', '2026-04-14 22:40:15');
INSERT INTO `service_category` VALUES (7, '家政服务', 'HOUSEKEEPING', '🧹', 7, '保洁、保姆、月嫂', 1, '2026-04-14 22:40:15', '2026-04-14 22:40:15');
INSERT INTO `service_category` VALUES (8, '汽车服务', 'AUTOMOTIVE', '🚗', 8, '洗车、维修、加油站', 1, '2026-04-14 22:40:15', '2026-04-14 22:40:15');

-- ----------------------------
-- Table structure for survey
-- ----------------------------
DROP TABLE IF EXISTS `survey`;
CREATE TABLE `survey`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '问卷ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '问卷标题',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '问卷描述',
  `survey_type` tinyint NULL DEFAULT 1 COMMENT '问卷类型: 1-满意度调查 2-意见征集 3-其他',
  `start_time` datetime NULL DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `is_anonymous` tinyint NULL DEFAULT 0 COMMENT '是否匿名: 0-否 1-是',
  `max_answers` int NULL DEFAULT 0 COMMENT '最大答卷数(0为不限)',
  `current_answers` int NULL DEFAULT 0 COMMENT '当前答卷数',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态: 0-草稿 1-进行中 2-已结束',
  `admin_id` bigint NULL DEFAULT NULL COMMENT '创建管理员ID',
  `admin_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '创建管理员姓名',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_admin_id`(`admin_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '问卷表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of survey
-- ----------------------------
INSERT INTO `survey` VALUES (1, '社区物业服务满意度调查', '为了解业主对物业服务的满意程度，提升服务质量，特开展此次调查', 1, '2023-06-01 00:00:00', '2023-06-30 23:59:59', 0, 500, 45, 2, 10, '管理员', '2026-04-14 23:01:11', '2026-04-14 23:03:54');
INSERT INTO `survey` VALUES (2, '小区停车位管理意见征集', '针对小区停车位紧张、管理混乱等问题，征集业主意见建议', 2, '2023-07-01 00:00:00', '2023-07-31 23:59:59', 1, 0, 28, 2, 10, '管理员', '2026-04-14 23:01:11', '2026-04-14 23:03:54');
INSERT INTO `survey` VALUES (3, '社区活动需求调研', '了解社区居民对各类活动的兴趣和需求，以便组织更合适的社区活动', 3, '2023-05-01 00:00:00', '2023-05-15 23:59:59', 0, 300, 300, 2, 10, '管理员', '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey` VALUES (4, '周边环境如何', '该问卷是对周边服务环境调查', 1, NULL, '2026-04-19 19:22:00', 0, 0, 0, 1, NULL, NULL, '2026-04-17 11:22:57', '2026-04-17 11:23:04');

-- ----------------------------
-- Table structure for survey_answer
-- ----------------------------
DROP TABLE IF EXISTS `survey_answer`;
CREATE TABLE `survey_answer`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '答卷ID',
  `survey_id` bigint NOT NULL COMMENT '问卷ID',
  `customer_id` bigint NULL DEFAULT NULL COMMENT '答卷客户ID(匿名则为空)',
  `customer_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '答卷客户姓名',
  `answer_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '答卷时间',
  `ip_address` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'IP地址',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_survey_id`(`survey_id` ASC) USING BTREE,
  INDEX `idx_customer_id`(`customer_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '问卷答卷表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of survey_answer
-- ----------------------------
INSERT INTO `survey_answer` VALUES (1, 1, 1, '张三', '2023-06-05 10:00:00', '192.168.1.100', '2026-04-14 23:01:11');
INSERT INTO `survey_answer` VALUES (2, 1, 3, '王五', '2023-06-06 14:30:00', '192.168.1.101', '2026-04-14 23:01:11');
INSERT INTO `survey_answer` VALUES (3, 1, 4, '赵六', '2023-06-07 09:00:00', '192.168.1.102', '2026-04-14 23:01:11');
INSERT INTO `survey_answer` VALUES (4, 1, 5, '钱七', '2023-06-08 16:00:00', '192.168.1.103', '2026-04-14 23:01:11');
INSERT INTO `survey_answer` VALUES (5, 1, 6, '孙八', '2023-06-10 11:00:00', '192.168.1.104', '2026-04-14 23:01:11');
INSERT INTO `survey_answer` VALUES (6, 2, 1, NULL, '2023-07-02 10:00:00', '192.168.1.100', '2026-04-14 23:01:11');
INSERT INTO `survey_answer` VALUES (7, 2, 3, NULL, '2023-07-03 15:00:00', '192.168.1.101', '2026-04-14 23:01:11');
INSERT INTO `survey_answer` VALUES (8, 2, 4, NULL, '2023-07-05 09:00:00', '192.168.1.102', '2026-04-14 23:01:11');

-- ----------------------------
-- Table structure for survey_answer_detail
-- ----------------------------
DROP TABLE IF EXISTS `survey_answer_detail`;
CREATE TABLE `survey_answer_detail`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '答案ID',
  `answer_id` bigint NOT NULL COMMENT '答卷ID',
  `question_id` bigint NULL DEFAULT NULL COMMENT '问题ID',
  `option_id` bigint NULL DEFAULT NULL COMMENT '选项ID(选择题)',
  `answer_text` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '文本答案(填空题)',
  `score` int NULL DEFAULT NULL COMMENT '评分(评分题)',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_answer_id`(`answer_id` ASC) USING BTREE,
  INDEX `idx_question_id`(`question_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '问卷答案明细表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of survey_answer_detail
-- ----------------------------
INSERT INTO `survey_answer_detail` VALUES (1, 1, 1, 1, NULL, NULL, '2026-04-14 23:01:11');
INSERT INTO `survey_answer_detail` VALUES (2, 1, 2, 6, NULL, NULL, '2026-04-14 23:01:11');
INSERT INTO `survey_answer_detail` VALUES (3, 1, 3, 11, NULL, NULL, '2026-04-14 23:01:11');
INSERT INTO `survey_answer_detail` VALUES (4, 1, 4, 16, NULL, NULL, '2026-04-14 23:01:11');
INSERT INTO `survey_answer_detail` VALUES (5, 1, 4, 18, NULL, NULL, '2026-04-14 23:01:11');
INSERT INTO `survey_answer_detail` VALUES (6, 1, 4, 21, NULL, NULL, '2026-04-14 23:01:11');
INSERT INTO `survey_answer_detail` VALUES (7, 1, 5, NULL, '建议增加小区绿化，定期清理楼道杂物', NULL, '2026-04-14 23:01:11');
INSERT INTO `survey_answer_detail` VALUES (8, 1, 6, NULL, NULL, 5, '2026-04-14 23:01:11');
INSERT INTO `survey_answer_detail` VALUES (9, 2, 1, 2, NULL, NULL, '2026-04-14 23:01:11');
INSERT INTO `survey_answer_detail` VALUES (10, 2, 2, 7, NULL, NULL, '2026-04-14 23:01:11');
INSERT INTO `survey_answer_detail` VALUES (11, 2, 3, 12, NULL, NULL, '2026-04-14 23:01:11');
INSERT INTO `survey_answer_detail` VALUES (12, 2, 4, 16, NULL, NULL, '2026-04-14 23:01:11');
INSERT INTO `survey_answer_detail` VALUES (13, 2, 4, 17, NULL, NULL, '2026-04-14 23:01:11');
INSERT INTO `survey_answer_detail` VALUES (14, 2, 5, NULL, '保安服务态度很好', NULL, '2026-04-14 23:01:11');
INSERT INTO `survey_answer_detail` VALUES (15, 2, 6, NULL, NULL, 4, '2026-04-14 23:01:11');

-- ----------------------------
-- Table structure for survey_option
-- ----------------------------
DROP TABLE IF EXISTS `survey_option`;
CREATE TABLE `survey_option`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '选项ID',
  `question_id` bigint NOT NULL COMMENT '问题ID',
  `option_text` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '选项内容',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_question_id`(`question_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 34 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '问卷选项表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of survey_option
-- ----------------------------
INSERT INTO `survey_option` VALUES (1, 1, '非常满意', 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (2, 1, '满意', 2, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (3, 1, '一般', 3, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (4, 1, '不满意', 4, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (5, 1, '非常不满意', 5, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (6, 2, '非常满意', 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (7, 2, '满意', 2, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (8, 2, '一般', 3, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (9, 2, '不满意', 4, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (10, 2, '非常不满意', 5, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (11, 3, '非常满意', 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (12, 3, '满意', 2, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (13, 3, '一般', 3, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (14, 3, '不满意', 4, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (15, 3, '非常不满意', 5, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (16, 4, '环境卫生', 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (17, 4, '安保服务', 2, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (18, 4, '维修响应', 3, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (19, 4, '客服态度', 4, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (20, 4, '收费标准', 5, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (21, 4, '停车管理', 6, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (22, 4, '绿化养护', 7, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (23, 7, '充足', 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (24, 7, '基本满足', 2, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (25, 7, '不足', 3, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (26, 7, '严重不足', 4, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (27, 8, '摇号分配', 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (28, 8, '先到先得', 2, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (29, 8, '按房产面积分配', 3, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (30, 8, '竞价租赁', 4, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (31, 9, '满意', 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (32, 9, '一般', 2, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_option` VALUES (33, 9, '不满意', 3, '2026-04-14 23:01:11', '2026-04-14 23:01:11');

-- ----------------------------
-- Table structure for survey_question
-- ----------------------------
DROP TABLE IF EXISTS `survey_question`;
CREATE TABLE `survey_question`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '问题ID',
  `survey_id` bigint NOT NULL COMMENT '问卷ID',
  `question_text` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '问题内容',
  `question_type` tinyint NOT NULL COMMENT '问题类型: 1-单选 2-多选 3-填空 4-评分',
  `is_required` tinyint NULL DEFAULT 1 COMMENT '是否必答: 0-否 1-是',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_survey_id`(`survey_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '问卷问题表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of survey_question
-- ----------------------------
INSERT INTO `survey_question` VALUES (1, 1, '您对小区整体环境卫生满意吗？', 1, 1, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_question` VALUES (2, 1, '您对保安服务工作满意吗？', 1, 1, 2, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_question` VALUES (3, 1, '您对物业维修响应速度满意吗？', 1, 1, 3, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_question` VALUES (4, 1, '您认为物业哪些方面需要改进？(多选)', 2, 1, 4, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_question` VALUES (5, 1, '您对物业服务还有什么建议？', 3, 0, 5, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_question` VALUES (6, 1, '请对物业服务进行综合评分', 4, 1, 6, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_question` VALUES (7, 2, '您认为当前停车位是否充足？', 1, 1, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_question` VALUES (8, 2, '您支持以下哪种停车位管理方案？', 1, 1, 2, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_question` VALUES (9, 2, '您对停车费标准满意吗？', 1, 1, 3, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `survey_question` VALUES (10, 2, '您有其他建议吗？', 3, 0, 4, '2026-04-14 23:01:11', '2026-04-14 23:01:11');

-- ----------------------------
-- Table structure for unit
-- ----------------------------
DROP TABLE IF EXISTS `unit`;
CREATE TABLE `unit`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '单元ID',
  `building_id` bigint NOT NULL COMMENT '楼栋ID',
  `unit_no` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '单元编号',
  `unit_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '单元名称',
  `total_floors` int NULL DEFAULT 0 COMMENT '层数',
  `households_per_floor` int NULL DEFAULT 0 COMMENT '每层户数',
  `total_households` int NULL DEFAULT 0 COMMENT '总户数',
  `has_elevator` tinyint NULL DEFAULT 1 COMMENT '是否有电梯: 0-否 1-是',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态: 0-停用 1-启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_building_unit`(`building_id` ASC, `unit_no` ASC) USING BTREE,
  INDEX `idx_building_id`(`building_id` ASC) USING BTREE,
  CONSTRAINT `fk_unit_building` FOREIGN KEY (`building_id`) REFERENCES `building` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '单元信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of unit
-- ----------------------------
INSERT INTO `unit` VALUES (1, 1, '1单元', '1单元', 18, 4, 24, 1, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `unit` VALUES (2, 1, '2单元', '2单元', 18, 4, 24, 1, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `unit` VALUES (3, 1, '3单元', '3单元', 18, 4, 24, 1, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `unit` VALUES (4, 2, '1单元', '1单元', 18, 4, 24, 1, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `unit` VALUES (5, 2, '2单元', '2单元', 18, 4, 24, 1, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');
INSERT INTO `unit` VALUES (6, 2, '3单元', '3单元', 18, 4, 24, 1, 1, '2026-04-14 23:01:11', '2026-04-14 23:01:11');

-- ----------------------------
-- Table structure for worker_info
-- ----------------------------
DROP TABLE IF EXISTS `worker_info`;
CREATE TABLE `worker_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `customer_id` bigint NOT NULL COMMENT '客户ID',
  `customer_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '姓名',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `role_id` bigint NULL DEFAULT NULL COMMENT '角色ID',
  `role_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '角色名称',
  `work_status` int NULL DEFAULT 0 COMMENT '工作状态（0=空闲，1=工作中）',
  `work_experience` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '工作经验',
  `skills` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '技能标签',
  `order_count` int NULL DEFAULT 0 COMMENT '接单数量',
  `status` int NULL DEFAULT 1 COMMENT '状态（0=禁用，1=启用）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_customer_id`(`customer_id` ASC) USING BTREE,
  INDEX `idx_role_id`(`role_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  CONSTRAINT `fk_worker_customer` FOREIGN KEY (`customer_id`) REFERENCES `customer` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_worker_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '物业人员信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of worker_info
-- ----------------------------

SET FOREIGN_KEY_CHECKS = 1;
