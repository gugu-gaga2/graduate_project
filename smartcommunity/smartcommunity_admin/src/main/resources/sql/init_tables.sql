-- ============================================
-- 智慧社区管理系统 - 数据库表结构初始化脚本
-- 数据库: smartcommunity
-- 字符集: utf8mb4
-- ============================================

-- 1. 客户管理相关表 (customer表已存在)
-- customer表已有字段: role(角色), status(状态)
-- 权限控制通过 role 和 status 字段实现

-- 2. 在线报修管理表
DROP TABLE IF EXISTS `repair_order`;
CREATE TABLE `repair_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '工单ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '工单编号',
    `customer_id` BIGINT NOT NULL COMMENT '报修客户ID',
    `customer_name` VARCHAR(50) DEFAULT NULL COMMENT '报修人姓名',
    `contact_phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
    `address` VARCHAR(200) NOT NULL COMMENT '报修地址',
    `repair_type` TINYINT NOT NULL COMMENT '报修类型: 1-水电维修 2-门窗维修 3-公共设施 4-其他',
    `repair_content` VARCHAR(500) NOT NULL COMMENT '报修内容描述',
    `images` VARCHAR(1000) DEFAULT NULL COMMENT '图片地址(JSON数组)',
    `urgency_level` TINYINT DEFAULT 1 COMMENT '紧急程度: 1-一般 2-紧急 3-非常紧急',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待处理 1-处理中 2-已完成 3-已关闭 4-已取消',
    `assignee_id` BIGINT DEFAULT NULL COMMENT '指派维修人员ID',
    `assignee_name` VARCHAR(50) DEFAULT NULL COMMENT '维修人员姓名',
    `assign_time` DATETIME DEFAULT NULL COMMENT '指派时间',
    `complete_time` DATETIME DEFAULT NULL COMMENT '完成时间',
    `repair_result` VARCHAR(500) DEFAULT NULL COMMENT '维修结果说明',
    `feedback` VARCHAR(200) DEFAULT NULL COMMENT '用户反馈',
    `rating` TINYINT DEFAULT NULL COMMENT '用户评分: 1-5分',
    `admin_id` BIGINT DEFAULT NULL COMMENT '处理管理员ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_customer_id` (`customer_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='报修工单表';

-- 工单流转记录表
DROP TABLE IF EXISTS `repair_order_log`;
CREATE TABLE `repair_order_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `order_id` BIGINT NOT NULL COMMENT '工单ID',
    `operator_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
    `operator_name` VARCHAR(50) DEFAULT NULL COMMENT '操作人姓名',
    `operator_type` TINYINT NOT NULL COMMENT '操作人类型: 1-客户 2-管理员 3-维修人员',
    `action` VARCHAR(50) NOT NULL COMMENT '操作动作',
    `from_status` TINYINT DEFAULT NULL COMMENT '原状态',
    `to_status` TINYINT DEFAULT NULL COMMENT '新状态',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工单流转记录表';

-- 3. 车位信息管理表
DROP TABLE IF EXISTS `parking_space`;
CREATE TABLE `parking_space` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '车位ID',
    `space_no` VARCHAR(30) NOT NULL COMMENT '车位编号',
    `area_code` VARCHAR(20) DEFAULT NULL COMMENT '区域编码',
    `area_name` VARCHAR(50) DEFAULT NULL COMMENT '区域名称',
    `floor` INT DEFAULT NULL COMMENT '所在楼层',
    `space_type` TINYINT DEFAULT 1 COMMENT '车位类型: 1-普通车位 2-子母车位 3-加宽车位',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-空闲 1-已租 2-已售 3-维护中',
    `owner_id` BIGINT DEFAULT NULL COMMENT '业主ID',
    `owner_name` VARCHAR(50) DEFAULT NULL COMMENT '业主姓名',
    `owner_phone` VARCHAR(20) DEFAULT NULL COMMENT '业主电话',
    `price` DECIMAL(10,2) DEFAULT NULL COMMENT '销售价格',
    `rent_price` DECIMAL(10,2) DEFAULT NULL COMMENT '租赁价格(月)',
    `area_size` DECIMAL(10,2) DEFAULT NULL COMMENT '车位面积(平方米)',
    `remark` VARCHAR(200) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_space_no` (`space_no`),
    KEY `idx_status` (`status`),
    KEY `idx_owner_id` (`owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='车位信息表';

-- 4. 车位租买管理表
DROP TABLE IF EXISTS `parking_rental`;
CREATE TABLE `parking_rental` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `contract_no` VARCHAR(50) NOT NULL COMMENT '合同编号',
    `space_id` BIGINT NOT NULL COMMENT '车位ID',
    `space_no` VARCHAR(30) NOT NULL COMMENT '车位编号',
    `customer_id` BIGINT NOT NULL COMMENT '客户ID',
    `customer_name` VARCHAR(50) NOT NULL COMMENT '客户姓名',
    `customer_phone` VARCHAR(20) DEFAULT NULL COMMENT '客户电话',
    `deal_type` TINYINT NOT NULL COMMENT '交易类型: 1-租赁 2-购买',
    `start_date` DATE DEFAULT NULL COMMENT '开始日期(租赁)',
    `end_date` DATE DEFAULT NULL COMMENT '结束日期(租赁)',
    `deal_price` DECIMAL(10,2) NOT NULL COMMENT '成交价格',
    `payment_method` TINYINT DEFAULT NULL COMMENT '付款方式: 1-全款 2-分期 3-月付',
    `payment_status` TINYINT DEFAULT 0 COMMENT '付款状态: 0-未支付 1-部分支付 2-已付清',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待审核 1-生效中 2-已完成 3-已取消',
    `admin_id` BIGINT DEFAULT NULL COMMENT '办理管理员ID',
    `admin_name` VARCHAR(50) DEFAULT NULL COMMENT '办理管理员姓名',
    `contract_file` VARCHAR(200) DEFAULT NULL COMMENT '合同文件路径',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_contract_no` (`contract_no`),
    KEY `idx_space_id` (`space_id`),
    KEY `idx_customer_id` (`customer_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='车位租买记录表';

-- 租买付款记录表
DROP TABLE IF EXISTS `parking_payment`;
CREATE TABLE `parking_payment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '付款记录ID',
    `rental_id` BIGINT NOT NULL COMMENT '租买记录ID',
    `payment_no` VARCHAR(50) NOT NULL COMMENT '付款单号',
    `payment_amount` DECIMAL(10,2) NOT NULL COMMENT '付款金额',
    `payment_type` TINYINT NOT NULL COMMENT '付款类型: 1-首付 2-分期款 3-尾款 4-月租',
    `payment_time` DATETIME DEFAULT NULL COMMENT '付款时间',
    `payment_method` TINYINT DEFAULT NULL COMMENT '支付方式: 1-现金 2-银行卡 3-微信 4-支付宝',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待支付 1-已支付 2-已退款',
    `remark` VARCHAR(200) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_payment_no` (`payment_no`),
    KEY `idx_rental_id` (`rental_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='车位付款记录表';

-- 5. 社区信息管理表
-- 社区表
DROP TABLE IF EXISTS `community`;
CREATE TABLE `community` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '社区ID',
    `name` VARCHAR(100) NOT NULL COMMENT '社区名称',
    `code` VARCHAR(30) NOT NULL COMMENT '社区编码',
    `address` VARCHAR(200) DEFAULT NULL COMMENT '社区地址',
    `total_area` DECIMAL(10,2) DEFAULT NULL COMMENT '总面积(平方米)',
    `total_buildings` INT DEFAULT 0 COMMENT '总楼栋数',
    `total_units` INT DEFAULT 0 COMMENT '总单元数',
    `total_households` INT DEFAULT 0 COMMENT '总户数',
    `developer` VARCHAR(100) DEFAULT NULL COMMENT '开发商',
    `property_company` VARCHAR(100) DEFAULT NULL COMMENT '物业公司',
    `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '社区简介',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-停用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='社区信息表';

-- 楼栋表
DROP TABLE IF EXISTS `building`;
CREATE TABLE `building` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '楼栋ID',
    `community_id` BIGINT NOT NULL COMMENT '社区ID',
    `building_no` VARCHAR(20) NOT NULL COMMENT '楼栋编号',
    `building_name` VARCHAR(50) NOT NULL COMMENT '楼栋名称',
    `building_type` TINYINT DEFAULT 1 COMMENT '楼栋类型: 1-住宅 2-商铺 3-办公',
    `total_floors` INT DEFAULT 0 COMMENT '总层数',
    `total_units` INT DEFAULT 0 COMMENT '总单元数',
    `total_households` INT DEFAULT 0 COMMENT '总户数',
    `build_year` INT DEFAULT NULL COMMENT '建造年份',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-停用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_community_building` (`community_id`, `building_no`),
    KEY `idx_community_id` (`community_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='楼栋信息表';

-- 单元表
DROP TABLE IF EXISTS `unit`;
CREATE TABLE `unit` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '单元ID',
    `building_id` BIGINT NOT NULL COMMENT '楼栋ID',
    `unit_no` VARCHAR(20) NOT NULL COMMENT '单元编号',
    `unit_name` VARCHAR(50) NOT NULL COMMENT '单元名称',
    `total_floors` INT DEFAULT 0 COMMENT '层数',
    `households_per_floor` INT DEFAULT 0 COMMENT '每层户数',
    `total_households` INT DEFAULT 0 COMMENT '总户数',
    `has_elevator` TINYINT DEFAULT 1 COMMENT '是否有电梯: 0-否 1-是',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-停用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_building_unit` (`building_id`, `unit_no`),
    KEY `idx_building_id` (`building_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='单元信息表';

-- 房屋表
DROP TABLE IF EXISTS `house`;
CREATE TABLE `house` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '房屋ID',
    `unit_id` BIGINT NOT NULL COMMENT '单元ID',
    `building_id` BIGINT NOT NULL COMMENT '楼栋ID',
    `community_id` BIGINT NOT NULL COMMENT '社区ID',
    `house_no` VARCHAR(30) NOT NULL COMMENT '房屋编号(如: 1-101)',
    `floor` INT NOT NULL COMMENT '所在楼层',
    `room_count` INT DEFAULT 0 COMMENT '房间数',
    `hall_count` INT DEFAULT 0 COMMENT '客厅数',
    `area_size` DECIMAL(10,2) DEFAULT NULL COMMENT '面积(平方米)',
    `house_type` VARCHAR(20) DEFAULT NULL COMMENT '户型(如: 3室2厅)',
    `orientation` VARCHAR(20) DEFAULT NULL COMMENT '朝向',
    `decoration` TINYINT DEFAULT NULL COMMENT '装修情况: 1-毛坯 2-简装 3-精装 4-豪装',
    `property_type` TINYINT DEFAULT 1 COMMENT '物业类型: 1-住宅 2-商铺 3-办公',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-空闲 1-自住 2-已售 3-已租',
    `rent_price` DECIMAL(10,2) DEFAULT NULL COMMENT '月租金',
    `sale_price` DECIMAL(10,2) DEFAULT NULL COMMENT '售价',
    `owner_id` BIGINT DEFAULT NULL COMMENT '业主ID',
    `owner_name` VARCHAR(50) DEFAULT NULL COMMENT '业主姓名',
    `owner_phone` VARCHAR(20) DEFAULT NULL COMMENT '业主电话',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '房屋描述',
    `images` VARCHAR(1000) DEFAULT NULL COMMENT '房屋图片(JSON数组)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_unit_house` (`unit_id`, `house_no`),
    KEY `idx_building_id` (`building_id`),
    KEY `idx_community_id` (`community_id`),
    KEY `idx_owner_id` (`owner_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='房屋信息表';

-- 房屋租买记录表
DROP TABLE IF EXISTS `house_rental`;
CREATE TABLE `house_rental` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `contract_no` VARCHAR(50) NOT NULL COMMENT '合同编号',
    `house_id` BIGINT NOT NULL COMMENT '房屋ID',
    `house_no` VARCHAR(30) NOT NULL COMMENT '房屋编号',
    `community_id` BIGINT NOT NULL COMMENT '社区ID',
    `community_name` VARCHAR(100) DEFAULT NULL COMMENT '社区名称',
    `customer_id` BIGINT NOT NULL COMMENT '客户ID',
    `customer_name` VARCHAR(50) NOT NULL COMMENT '客户姓名',
    `customer_phone` VARCHAR(20) DEFAULT NULL COMMENT '客户电话',
    `deal_type` TINYINT NOT NULL COMMENT '交易类型: 1-租赁 2-购买',
    `months` INT DEFAULT NULL COMMENT '租赁月数',
    `start_date` DATE DEFAULT NULL COMMENT '开始日期(租赁)',
    `end_date` DATE DEFAULT NULL COMMENT '结束日期(租赁)',
    `deal_price` DECIMAL(10,2) NOT NULL COMMENT '成交价格',
    `payment_method` TINYINT DEFAULT NULL COMMENT '付款方式: 1-全款 2-分期 3-月付',
    `payment_status` TINYINT DEFAULT 0 COMMENT '付款状态: 0-未支付 1-部分支付 2-已付清',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待审核 1-生效中 2-已完成 3-已取消 4-已拒绝',
    `admin_id` BIGINT DEFAULT NULL COMMENT '办理管理员ID',
    `admin_name` VARCHAR(50) DEFAULT NULL COMMENT '办理管理员姓名',
    `contract_file` VARCHAR(200) DEFAULT NULL COMMENT '合同文件路径',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_contract_no` (`contract_no`),
    KEY `idx_house_id` (`house_id`),
    KEY `idx_customer_id` (`customer_id`),
    KEY `idx_community_id` (`community_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='房屋租买记录表';

-- 居民档案表
DROP TABLE IF EXISTS `resident`;
CREATE TABLE `resident` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '居民ID',
    `community_id` BIGINT NOT NULL COMMENT '社区ID',
    `house_id` BIGINT DEFAULT NULL COMMENT '房屋ID',
    `name` VARCHAR(50) NOT NULL COMMENT '姓名',
    `gender` TINYINT DEFAULT 0 COMMENT '性别: 0-未知 1-男 2-女',
    `birth_date` DATE DEFAULT NULL COMMENT '出生日期',
    `id_card` VARCHAR(18) DEFAULT NULL COMMENT '身份证号',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `resident_type` TINYINT DEFAULT 1 COMMENT '居住类型: 1-业主 2-租户 3-家属',
    `relation_to_owner` VARCHAR(20) DEFAULT NULL COMMENT '与业主关系',
    `move_in_date` DATE DEFAULT NULL COMMENT '入住日期',
    `move_out_date` DATE DEFAULT NULL COMMENT '搬出日期',
    `is_owner` TINYINT DEFAULT 0 COMMENT '是否为业主: 0-否 1-是',
    `emergency_contact` VARCHAR(50) DEFAULT NULL COMMENT '紧急联系人',
    `emergency_phone` VARCHAR(20) DEFAULT NULL COMMENT '紧急联系电话',
    `remark` VARCHAR(200) DEFAULT NULL COMMENT '备注',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-迁出 1-居住中',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_id_card` (`id_card`),
    KEY `idx_community_id` (`community_id`),
    KEY `idx_house_id` (`house_id`),
    KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='居民档案表';

-- 6. 周边服务管理表
-- 服务分类表
DROP TABLE IF EXISTS `service_category`;
CREATE TABLE `service_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `code` VARCHAR(30) DEFAULT NULL COMMENT '分类编码',
    `icon` VARCHAR(200) DEFAULT NULL COMMENT '分类图标',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '分类描述',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-停用 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务分类表';

-- 商户表
DROP TABLE IF EXISTS `merchant`;
CREATE TABLE `merchant` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商户ID',
    `name` VARCHAR(100) NOT NULL COMMENT '商户名称',
    `category_id` BIGINT NOT NULL COMMENT '服务分类ID',
    `contact_person` VARCHAR(50) DEFAULT NULL COMMENT '联系人',
    `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `address` VARCHAR(200) DEFAULT NULL COMMENT '商户地址',
    `longitude` DECIMAL(10,6) DEFAULT NULL COMMENT '经度',
    `latitude` DECIMAL(10,6) DEFAULT NULL COMMENT '纬度',
    `business_hours` VARCHAR(100) DEFAULT NULL COMMENT '营业时间',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '商户简介',
    `images` VARCHAR(1000) DEFAULT NULL COMMENT '图片(JSON数组)',
    `logo` VARCHAR(200) DEFAULT NULL COMMENT '商户logo',
    `rating` DECIMAL(2,1) DEFAULT 5.0 COMMENT '评分',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-停用 1-营业中',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商户信息表';

-- 7. 问卷调查管理表
-- 问卷表
DROP TABLE IF EXISTS `survey`;
CREATE TABLE `survey` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '问卷ID',
    `title` VARCHAR(100) NOT NULL COMMENT '问卷标题',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '问卷描述',
    `survey_type` TINYINT DEFAULT 1 COMMENT '问卷类型: 1-满意度调查 2-意见征集 3-其他',
    `start_time` DATETIME DEFAULT NULL COMMENT '开始时间',
    `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
    `is_anonymous` TINYINT DEFAULT 0 COMMENT '是否匿名: 0-否 1-是',
    `max_answers` INT DEFAULT 0 COMMENT '最大答卷数(0为不限)',
    `current_answers` INT DEFAULT 0 COMMENT '当前答卷数',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-草稿 1-进行中 2-已结束',
    `admin_id` BIGINT DEFAULT NULL COMMENT '创建管理员ID',
    `admin_name` VARCHAR(50) DEFAULT NULL COMMENT '创建管理员姓名',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`),
    KEY `idx_admin_id` (`admin_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='问卷表';

-- 问卷问题表
DROP TABLE IF EXISTS `survey_question`;
CREATE TABLE `survey_question` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '问题ID',
    `survey_id` BIGINT NOT NULL COMMENT '问卷ID',
    `question_text` VARCHAR(500) NOT NULL COMMENT '问题内容',
    `question_type` TINYINT NOT NULL COMMENT '问题类型: 1-单选 2-多选 3-填空 4-评分',
    `is_required` TINYINT DEFAULT 1 COMMENT '是否必答: 0-否 1-是',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_survey_id` (`survey_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='问卷问题表';

-- 问卷选项表
DROP TABLE IF EXISTS `survey_option`;
CREATE TABLE `survey_option` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '选项ID',
    `question_id` BIGINT NOT NULL COMMENT '问题ID',
    `option_text` VARCHAR(200) NOT NULL COMMENT '选项内容',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_question_id` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='问卷选项表';

-- 问卷答卷表
DROP TABLE IF EXISTS `survey_answer`;
CREATE TABLE `survey_answer` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '答卷ID',
    `survey_id` BIGINT NOT NULL COMMENT '问卷ID',
    `customer_id` BIGINT DEFAULT NULL COMMENT '答卷客户ID(匿名则为空)',
    `customer_name` VARCHAR(50) DEFAULT NULL COMMENT '答卷客户姓名',
    `answer_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '答卷时间',
    `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_survey_id` (`survey_id`),
    KEY `idx_customer_id` (`customer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='问卷答卷表';

-- 问卷答案明细表
DROP TABLE IF EXISTS `survey_answer_detail`;
CREATE TABLE `survey_answer_detail` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '答案ID',
    `answer_id` BIGINT NOT NULL COMMENT '答卷ID',
    `question_id` BIGINT DEFAULT NULL COMMENT '问题ID',
    `option_id` BIGINT DEFAULT NULL COMMENT '选项ID(选择题)',
    `answer_text` VARCHAR(500) DEFAULT NULL COMMENT '文本答案(填空题)',
    `score` INT DEFAULT NULL COMMENT '评分(评分题)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_answer_id` (`answer_id`),
    KEY `idx_question_id` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='问卷答案明细表';

ALTER TABLE `survey_answer_detail` MODIFY `question_id` BIGINT DEFAULT NULL COMMENT '问题ID';



-- 8. 通知公告表
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `title` VARCHAR(100) NOT NULL COMMENT '公告标题',
    `content` TEXT NOT NULL COMMENT '公告内容',
    `notice_type` TINYINT DEFAULT 1 COMMENT '公告类型: 1-通知 2-公告 3-紧急通知 4-活动通知',
    `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
    `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间',
    `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶: 0-否 1-是',
    `target_type` TINYINT DEFAULT 0 COMMENT '目标类型: 0-全部 1-指定社区 2-指定用户',
    `target_ids` VARCHAR(500) DEFAULT NULL COMMENT '目标ID列表(JSON数组)',
    `read_count` INT DEFAULT 0 COMMENT '阅读次数',
    `cover_image` VARCHAR(200) DEFAULT NULL COMMENT '封面图片',
    `attachments` VARCHAR(1000) DEFAULT NULL COMMENT '附件(JSON数组)',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-草稿 1-已发布 2-已撤回',
    `admin_id` BIGINT DEFAULT NULL COMMENT '发布管理员ID',
    `admin_name` VARCHAR(50) DEFAULT NULL COMMENT '发布管理员姓名',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`),
    KEY `idx_publish_time` (`publish_time`),
    KEY `idx_admin_id` (`admin_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知公告表';

-- 公告阅读记录表
DROP TABLE IF EXISTS `notice_read`;
CREATE TABLE `notice_read` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `notice_id` BIGINT NOT NULL COMMENT '公告ID',
    `customer_id` BIGINT NOT NULL COMMENT '客户ID',
    `read_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '阅读时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_notice_customer` (`notice_id`, `customer_id`),
    KEY `idx_customer_id` (`customer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公告阅读记录表';

-- ============================================
-- 初始化数据
-- ============================================

-- 初始化服务分类数据（与 nearby_service_data.sql 保持一致）
INSERT INTO `service_category` (`name`, `code`, `icon`, `sort_order`, `description`, `status`) VALUES
('餐饮美食', 'FOOD', '🍽️', 1, '各类餐厅、小吃、饮品店', 1),
('生活服务', 'LIFE', '🏪', 2, '便利店、洗衣店、维修服务等', 1),
('医疗健康', 'HEALTH', '🏥', 3, '医院、诊所、药店', 1),
('教育培训', 'EDUCATION', '📚', 4, '培训学校、兴趣班', 1),
('休闲娱乐', 'ENTERTAINMENT', '🎮', 5, '健身房、电影院、KTV', 1),
('美容美发', 'BEAUTY', '💇', 6, '理发店、美容院、美甲店', 1),
('家政服务', 'HOUSEKEEPING', '🧹', 7, '保洁、保姆、月嫂', 1),
('汽车服务', 'AUTOMOTIVE', '🚗', 8, '洗车、维修、加油站', 1);
