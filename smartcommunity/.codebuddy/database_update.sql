-- ============================================
-- 智慧社区管理系统数据库修改脚本
-- ============================================

-- 请先创建数据库（如果不存在）
-- CREATE DATABASE IF NOT EXISTS smartcommunity DEFAULT CHARSET utf8mb4;

-- 选择数据库
USE smartcommunity;

-- ============================================
-- 1. 修改 customer 表：增加 userType 字段（INT类型）
-- 注意：如果字段已存在导致报错，请注释掉ALTER语句
-- ============================================
-- 如果字段已存在，先删除旧字段
ALTER TABLE customer DROP COLUMN userType;

ALTER TABLE customer ADD COLUMN userType INT DEFAULT 0 COMMENT '用户类型（0=游客，1=居民，2=工作人员）';

UPDATE customer SET userType = 0 WHERE userType IS NULL;

-- ============================================
-- 2. 修改 resident 表：增加 customerId 和 verifyStatus 字段
-- ============================================
ALTER TABLE resident ADD COLUMN customerId BIGINT COMMENT '关联客户ID';

ALTER TABLE resident ADD COLUMN verifyStatus INT DEFAULT 0 COMMENT '审核状态（0=待审核，1=已通过，2=已拒绝）';

ALTER TABLE resident ADD COLUMN applicationId BIGINT COMMENT '关联申请表ID';

-- ============================================
-- 3. 新增 role 表：角色表（管理物业人员角色类型）
-- ============================================
CREATE TABLE `role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
    `description` VARCHAR(255) COMMENT '角色描述',
    `status` INT DEFAULT 1 COMMENT '状态（0=禁用，1=启用）',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 插入默认角色数据
INSERT INTO `role` (`role_name`, `role_code`, `description`, `status`, `sort_order`) VALUES
('维修师傅', 'repair_worker', '负责社区设施维修工作', 1, 1);

INSERT INTO `role` (`role_name`, `role_code`, `description`, `status`, `sort_order`) VALUES
('清洁工', 'cleaner', '负责社区环境卫生清洁', 1, 2);

INSERT INTO `role` (`role_name`, `role_code`, `description`, `status`, `sort_order`) VALUES
('家政阿姨', 'housekeeper', '提供家政服务', 1, 3);

INSERT INTO `role` (`role_name`, `role_code`, `description`, `status`, `sort_order`) VALUES
('保安', 'security', '负责社区安全保障', 1, 4);

INSERT INTO `role` (`role_name`, `role_code`, `description`, `status`, `sort_order`) VALUES
('园丁', 'gardener', '负责社区绿化养护', 1, 5);

INSERT INTO `role` (`role_name`, `role_code`, `description`, `status`, `sort_order`) VALUES
('电工', 'electrician', '负责电路维修', 1, 6);

INSERT INTO `role` (`role_name`, `role_code`, `description`, `status`, `sort_order`) VALUES
('水暖工', 'plumber', '负责水管维修', 1, 7);

-- ============================================
-- 4. 新增 identity_application 表：身份申请表
-- ============================================
CREATE TABLE `identity_application` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `application_no` VARCHAR(50) NOT NULL COMMENT '申请编号',
    `customer_id` BIGINT NOT NULL COMMENT '申请人ID',
    `customer_name` VARCHAR(50) NOT NULL COMMENT '申请人姓名',
    `customer_phone` VARCHAR(20) COMMENT '申请人电话',
    `application_type` INT NOT NULL COMMENT '申请类型（1=居民申请，2=物业人员申请）',
    `target_role` VARCHAR(50) COMMENT '目标角色（居民/物业角色名称）',
    `role_id` BIGINT COMMENT '物业角色ID（申请物业时填写）',
    `house_id` BIGINT COMMENT '房屋ID（居民申请时填写）',
    `community_id` BIGINT COMMENT '小区ID',
    `resident_info` TEXT COMMENT '居民信息JSON（姓名、性别、身份证、与户主关系等）',
    `work_experience` TEXT COMMENT '工作经验（物业申请时填写）',
    `status` INT DEFAULT 0 COMMENT '状态（0=待审核，1=已通过，2=已拒绝）',
    `admin_id` BIGINT COMMENT '审核人ID',
    `admin_name` VARCHAR(50) COMMENT '审核人姓名',
    `reject_reason` VARCHAR(255) COMMENT '拒绝原因',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_application_no` (`application_no`),
    KEY `idx_customer_id` (`customer_id`),
    KEY `idx_status` (`status`),
    KEY `idx_application_type` (`application_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='身份申请表';

-- ============================================
-- 5. 新增 worker_info 表：物业人员信息表
-- ============================================
CREATE TABLE `worker_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `customer_id` BIGINT NOT NULL COMMENT '客户ID',
    `customer_name` VARCHAR(50) NOT NULL COMMENT '姓名',
    `phone` VARCHAR(20) COMMENT '手机号',
    `avatar` VARCHAR(255) COMMENT '头像',
    `role_id` BIGINT COMMENT '角色ID',
    `role_name` VARCHAR(50) COMMENT '角色名称',
    `work_status` INT DEFAULT 0 COMMENT '工作状态（0=空闲，1=工作中）',
    `work_experience` TEXT COMMENT '工作经验',
    `skills` VARCHAR(255) COMMENT '技能标签',
    `rating` DECIMAL(3,2) DEFAULT 5.00 COMMENT '评分',
    `order_count` INT DEFAULT 0 COMMENT '接单数量',
    `status` INT DEFAULT 1 COMMENT '状态（0=禁用，1=启用）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_customer_id` (`customer_id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物业人员信息表';

-- ============================================
-- 6. 修改 house 表：增加 applicationId 字段
-- ============================================
ALTER TABLE house ADD COLUMN application_id BIGINT COMMENT '关联申请表ID';

-- ============================================
-- 7. 修改 parking_rental 表：增加 applicationId 字段
-- ============================================
ALTER TABLE parking_rental ADD COLUMN application_id BIGINT COMMENT '关联申请表ID';

-- ============================================
-- 8. 添加索引优化查询性能
-- 注意：如果索引已存在会报错，可忽略继续执行
-- ============================================
-- 如果索引存在先删除（MySQL不支持IF EXISTS，先忽略报错）
-- ALTER TABLE resident DROP INDEX idx_customer_id;
-- ALTER TABLE resident DROP INDEX idx_verify_status;
-- ALTER TABLE resident DROP INDEX idx_house_id;
-- ALTER TABLE house DROP INDEX idx_owner_id;
-- ALTER TABLE house_rental DROP INDEX idx_customer_id;
-- ALTER TABLE house_rental DROP INDEX idx_status;

-- 添加索引（如果报错说明已存在，跳过即可）
ALTER TABLE resident ADD INDEX idx_customer_id (`customerId`);

ALTER TABLE resident ADD INDEX idx_verify_status (`verifyStatus`);

ALTER TABLE resident ADD INDEX idx_house_id (`houseId`);

ALTER TABLE house ADD INDEX idx_owner_id (`ownerId`);

ALTER TABLE house_rental ADD INDEX idx_customer_id (`customerId`);

ALTER TABLE house_rental ADD INDEX idx_status (`status`);
