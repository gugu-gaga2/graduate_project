-- ============================================
-- 房屋租买模块测试数据
-- 执行此脚本前请确保已执行 init_tables.sql
-- ============================================

-- 1. 为空闲房屋添加租金和售价信息
UPDATE `house` SET 
    `rent_price` = 3000.00,
    `sale_price` = 1800000.00,
    `description` = '精装修，南北通透，采光好，临近地铁',
    `owner_phone` = '13800002001'
WHERE `id` = 4;

UPDATE `house` SET 
    `rent_price` = 2500.00,
    `sale_price` = 1200000.00,
    `description` = '简装两居室，适合小家庭，配套设施齐全',
    `owner_phone` = '13800002002'
WHERE `id` = 8;

UPDATE `house` SET 
    `rent_price` = 3500.00,
    `sale_price` = 2000000.00,
    `description` = '精装修，楼层好，视野开阔，拎包入住',
    `owner_phone` = '13800002003'
WHERE `id` IN (57, 58);

-- 2. 添加更多可租买的房屋
-- 先插入更多单元和房屋数据
INSERT INTO `unit` (`building_id`, `unit_no`, `unit_name`, `total_floors`, `households_per_floor`, `total_households`, `has_elevator`, `status`) VALUES
(3, '1单元', '1单元', 24, 4, 32, 1, 1),
(3, '2单元', '2单元', 24, 4, 32, 1, 1),
(3, '3单元', '3单元', 24, 4, 32, 1, 1);

-- 阳光花园3号楼房屋数据
INSERT INTO `house` (`unit_id`, `building_id`, `community_id`, `house_no`, `floor`, `room_count`, `hall_count`, `area_size`, `house_type`, `orientation`, `decoration`, `property_type`, `status`, `rent_price`, `sale_price`, `owner_name`, `owner_phone`, `description`) VALUES
(4, 3, 1, '1-501', 5, 2, 1, 88.00, '2室1厅', '南', 2, 1, 0, 2800.00, 1500000.00, '王业主', '13900001001', '中层房源，采光充足，适合刚需'),
(4, 3, 1, '1-502', 5, 2, 1, 88.00, '2室1厅', '北', 2, 1, 0, 2500.00, 1400000.00, '李业主', '13900001002', '中层房源，安静舒适'),
(4, 3, 1, '1-801', 8, 3, 2, 125.00, '3室2厅', '南', 3, 1, 0, 4500.00, 2200000.00, '张业主', '13900001003', '高层精装三居室，视野开阔'),
(4, 3, 1, '1-1001', 10, 3, 2, 125.00, '3室2厅', '南', 4, 1, 0, 5000.00, 2500000.00, '赵业主', '13900001004', '高层豪华装修，拎包入住'),
(5, 3, 1, '2-601', 6, 2, 1, 90.00, '2室1厅', '南', 3, 1, 0, 3200.00, 1600000.00, '钱业主', '13900001005', '中层精装，性价比高'),
(5, 3, 1, '2-1201', 12, 4, 2, 160.00, '4室2厅', '南', 4, 1, 0, 6500.00, 3500000.00, '孙业主', '13900001006', '顶层复式，超大空间'),
(6, 3, 1, '3-301', 3, 3, 2, 130.00, '3室2厅', '南', 3, 1, 0, 4000.00, 2000000.00, '周业主', '13900001007', '低层三居，适合有老人的家庭'),
(6, 3, 1, '3-1501', 15, 3, 2, 130.00, '3室2厅', '南', 4, 1, 0, 5500.00, 2800000.00, '吴业主', '13900001008', '高层景观房，俯瞰全城');

-- 3. 添加一些租买申请记录（模拟真实业务场景）
INSERT INTO `house_rental` (`contract_no`, `house_id`, `house_no`, `community_id`, `community_name`, `customer_id`, `customer_name`, `customer_phone`, `deal_type`, `months`, `start_date`, `end_date`, `deal_price`, `payment_method`, `payment_status`, `status`, `admin_id`, `admin_name`, `remark`) VALUES
-- 已通过的租赁记录
('HR202603270001', 4, '1-202', 1, '阳光花园社区', 1, '测试用户1', '13800000001', 1, 12, '2026-03-01', '2027-03-01', 30000.00, 3, 2, 1, 1, '管理员张', '租期一年，月付'),
('HR202603270002', 8, '1-402', 1, '阳光花园社区', 2, '测试用户2', '13800000002', 1, 6, '2026-03-15', '2026-09-15', 15000.00, 1, 2, 1, 1, '管理员张', '短期租赁，一次性付清'),
-- 已通过的购买记录
('HR202603270003', 58, '2-202', 1, '阳光花园社区', 3, '测试用户3', '13800000003', 2, NULL, NULL, NULL, 2000000.00, 1, 2, 1, 1, '管理员李', '全款购房'),
-- 待审核的租赁申请
('HR202603270004', 59, '1-501', 1, '阳光花园社区', 4, '测试用户4', '13800000004', 1, 24, '2026-04-01', '2028-04-01', 67200.00, 2, 0, 0, NULL, NULL, '申请两年租赁，分期付款'),
-- 待审核的购买申请
('HR202603270005', 60, '1-502', 1, '阳光花园社区', 5, '测试用户5', '13800000005', 2, NULL, NULL, NULL, 1400000.00, 2, 0, 0, NULL, NULL, '申请购买，需分期付款'),
-- 已拒绝的申请
('HR202603270006', 61, '1-801', 1, '阳光花园社区', 6, '测试用户6', '13800000006', 1, 12, NULL, NULL, 54000.00, 3, 0, 4, 1, '管理员张', '信用记录不符要求');

-- 4. 更新已通过审核的房屋状态
-- 租赁状态的房屋（status=3）
UPDATE `house` SET `status` = 3, `owner_id` = 1, `owner_name` = '测试用户1', `owner_phone` = '13800000001' WHERE `id` = 4;
UPDATE `house` SET `status` = 3, `owner_id` = 2, `owner_name` = '测试用户2', `owner_phone` = '13800000002' WHERE `id` = 8;
-- 已售状态的房屋（status=2）
UPDATE `house` SET `status` = 2, `owner_id` = 3, `owner_name` = '测试用户3', `owner_phone` = '13800000003' WHERE `id` = 58;

-- 完成
SELECT '房屋租买模块测试数据添加完成！' AS message;
SELECT COUNT(*) AS available_houses FROM `house` WHERE `status` = 0 AND (`rent_price` > 0 OR `sale_price` > 0);
SELECT COUNT(*) AS pending_applications FROM `house_rental` WHERE `status` = 0;