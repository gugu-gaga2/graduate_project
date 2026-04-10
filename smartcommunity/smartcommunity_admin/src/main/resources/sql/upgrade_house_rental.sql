-- ============================================
-- 房产管理功能升级脚本
-- 执行此脚本前请备份数据库
-- ============================================

-- 1. 修改 house 表，添加新字段
ALTER TABLE `house` 
ADD COLUMN `rent_price` DECIMAL(10,2) DEFAULT NULL COMMENT '月租金' AFTER `status`,
ADD COLUMN `sale_price` DECIMAL(10,2) DEFAULT NULL COMMENT '售价' AFTER `rent_price`,
ADD COLUMN `owner_phone` VARCHAR(20) DEFAULT NULL COMMENT '业主电话' AFTER `owner_name`,
ADD COLUMN `description` VARCHAR(500) DEFAULT NULL COMMENT '房屋描述' AFTER `owner_phone`,
ADD COLUMN `images` VARCHAR(1000) DEFAULT NULL COMMENT '房屋图片(JSON数组)' AFTER `description`,
ADD INDEX `idx_status` (`status`);

-- 修改 house 表的 status 字段注释
ALTER TABLE `house` 
MODIFY COLUMN `status` TINYINT DEFAULT 0 COMMENT '状态: 0-空闲 1-自住 2-已售 3-已租';

-- 2. 创建房屋租买记录表
CREATE TABLE IF NOT EXISTS `house_rental` (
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

-- 3. 添加一些测试数据（可选）
-- 更新一些房屋的租金和售价信息
-- UPDATE `house` SET `rent_price` = 2000, `sale_price` = 1500000 WHERE `status` = 0 LIMIT 5;

-- 完成
SELECT '房产管理功能升级完成！' AS message;