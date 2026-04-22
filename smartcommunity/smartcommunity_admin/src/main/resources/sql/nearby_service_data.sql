-- ============================================
-- 周边服务模块测试数据
-- 执行此脚本前请确保已执行 init_tables.sql
-- ============================================

-- ============================================
-- 周边服务模块测试数据
-- 执行此脚本前请确保已执行 init_tables.sql（分类数据已包含在 init_tables.sql 中）
-- ============================================

-- ============================================
-- 商家数据（阳光花园社区周边）
-- 坐标范围：北京市朝阳区附近（116.4°E, 39.9°N）
-- ============================================

-- 餐饮美食类（categoryId = 1）
INSERT INTO `merchant` (`name`, `category_id`, `contact_person`, `contact_phone`, `address`, `longitude`, `latitude`, `business_hours`, `description`, `images`, `logo`, `rating`, `status`) VALUES
('老北京炸酱面馆', 1, '张老板', '13800001001', '阳光花园小区底商A102', 116.482345, 39.912345, '08:00-21:00', '正宗老北京炸酱面，传承百年工艺，味道地道，分量足，价格实惠。', '["https://example.com/img/merchant1-1.jpg","https://example.com/img/merchant1-2.jpg"]', 'https://example.com/logo/zhajiang.png', 4.8, 1),
('川味轩火锅', 1, '李经理', '13800001002', '阳光大道88号', 116.483456, 39.913456, '11:00-23:00', '地道川味火锅，麻辣鲜香，食材新鲜，环境优雅，服务周到。', '["https://example.com/img/merchant2-1.jpg"]', 'https://example.com/logo/hotpot.png', 4.9, 1),
('星巴克咖啡', 1, '王店长', '13800001003', '阳光商业广场1层', 116.484567, 39.914567, '07:00-22:00', '全球知名连锁咖啡品牌，提供优质咖啡饮品和轻食，环境舒适。', '["https://example.com/img/merchant3-1.jpg"]', 'https://example.com/logo/starbucks.png', 4.7, 1),
('小肥羊烧烤', 1, '赵老板', '13800001004', '碧水路168号', 116.485678, 39.915678, '17:00-02:00', '正宗内蒙古风味烧烤，羊肉新鲜，炭火烤制，配以秘制蘸料。', '["https://example.com/img/merchant4-1.jpg"]', 'https://example.com/logo/barbecue.png', 4.6, 1),
('麦当劳快餐', 1, '钱经理', '13800001005', '阳光花园西门', 116.481234, 39.911234, '06:00-24:00', '国际知名快餐品牌，汉堡、薯条、炸鸡等经典美食，快捷便利。', '["https://example.com/img/merchant5-1.jpg"]', 'https://example.com/logo/mcdonalds.png', 4.5, 1);

-- 生活服务类（categoryId = 2）
INSERT INTO `merchant` (`name`, `category_id`, `contact_person`, `contact_phone`, `address`, `longitude`, `latitude`, `business_hours`, `description`, `images`, `logo`, `rating`, `status`) VALUES
('阳光便利店', 2, '孙店长', '13800002001', '阳光花园小区底商B201', 116.482567, 39.912567, '07:00-23:00', '24小时便利店，日用品、零食、饮料一应俱全，送货上门服务。', '["https://example.com/img/merchant6-1.jpg"]', 'https://example.com/logo/convenience.png', 4.4, 1),
('蓝天洗衣店', 2, '周老板', '13800002002', '阳光大道156号', 116.483678, 39.913678, '08:00-20:00', '专业干洗、水洗服务，衣物护理、修补、熨烫，品质保证。', '["https://example.com/img/merchant7-1.jpg"]', 'https://example.com/logo/laundry.png', 4.6, 1),
('快递驿站', 2, '吴站长', '13800002003', '阳光花园小区南门', 116.484789, 39.914789, '09:00-21:00', '快递收发、代寄服务，包裹临时寄存，上门取件服务。', '["https://example.com/img/merchant8-1.jpg"]', 'https://example.com/logo/express.png', 4.3, 1),
('家电维修中心', 2, '郑师傅', '13800002004', '碧水路88号', 116.485890, 39.915890, '08:30-18:00', '专业家电维修：空调、冰箱、洗衣机、电视等，上门服务。', '["https://example.com/img/merchant9-1.jpg"]', 'https://example.com/logo/repair.png', 4.7, 1);

-- 医疗健康类（categoryId = 3）
INSERT INTO `merchant` (`name`, `category_id`, `contact_person`, `contact_phone`, `address`, `longitude`, `latitude`, `business_hours`, `description`, `images`, `logo`, `rating`, `status`) VALUES
('阳光社区卫生站', 3, '陈医生', '13800003001', '阳光花园小区C栋1层', 116.482789, 39.912789, '08:00-18:00', '社区卫生服务站，提供基本医疗、预防保健、健康咨询服务。', '["https://example.com/img/merchant10-1.jpg"]', 'https://example.com/logo/clinic.png', 4.8, 1),
('同仁堂药店', 3, '黄药师', '13800003002', '阳光商业广场B栋', 116.483890, 39.913890, '08:00-22:00', '百年老字号药店，中西成药、保健品、医疗器械齐全。', '["https://example.com/img/merchant11-1.jpg"]', 'https://example.com/logo/pharmacy.png', 4.9, 1),
('康复理疗馆', 3, '林师傅', '13800003003', '阳光大道200号', 116.484901, 39.914901, '09:00-21:00', '中医推拿、针灸理疗、艾灸拔罐，专业调理颈肩腰腿痛。', '["https://example.com/img/merchant12-1.jpg"]', 'https://example.com/logo/massage.png', 4.6, 1);

-- 教育培训类（categoryId = 4）
INSERT INTO `merchant` (`name`, `category_id`, `contact_person`, `contact_phone`, `address`, `longitude`, `latitude`, `business_hours`, `description`, `images`, `logo`, `rating`, `status`) VALUES
('阳光英语培训中心', 4, '何校长', '13800004001', '阳光大厦5层', 116.482901, 39.912901, '09:00-21:00', '专业英语培训机构，少儿英语、成人英语、雅思托福培训。', '["https://example.com/img/merchant13-1.jpg"]', 'https://example.com/logo/english.png', 4.7, 1),
('启航美术培训', 4, '徐老师', '13800004002', '碧水路256号', 116.483012, 39.913012, '09:00-18:00', '少儿美术培训，素描、水彩、油画、国画，培养艺术兴趣。', '["https://example.com/img/merchant14-1.jpg"]', 'https://example/logo/art.png', 4.8, 1),
('小天鹅舞蹈学校', 4, '马老师', '13800004003', '阳光花园会所2层', 116.484123, 39.914123, '10:00-20:00', '专业舞蹈培训，芭蕾、民族舞、拉丁舞、街舞，考级培训。', '["https://example.com/img/merchant15-1.jpg"]', 'https://example.com/logo/dance.png', 4.6, 1);

-- 休闲娱乐类（categoryId = 5）
INSERT INTO `merchant` (`name`, `category_id`, `contact_person`, `contact_phone`, `address`, `longitude`, `latitude`, `business_hours`, `description`, `images`, `logo`, `rating`, `status`) VALUES
('阳光健身俱乐部', 5, '刘教练', '13800005001', '阳光商业广场3层', 116.482234, 39.912234, '06:00-23:00', '高端健身房，器械齐全，瑜伽、动感单车、私教课程。', '["https://example.com/img/merchant16-1.jpg"]', 'https://example.com/logo/gym.png', 4.7, 1),
('万达影城', 5, '张经理', '13800005002', '阳光万达广场5层', 116.483345, 39.913345, '09:00-24:00', '现代化影院，IMAX巨幕厅，杜比全景声，舒适观影体验。', '["https://example.com/img/merchant17-1.jpg"]', 'https://example.com/logo/cinema.png', 4.8, 1),
('欢乐KTV', 5, '王经理', '13800005003', '阳光花园商业街', 116.484456, 39.914456, '12:00-02:00', '量贩式KTV，包间宽敞，音响效果好，酒水小吃齐全。', '["https://example.com/img/merchant18-1.jpg"]', 'https://example.com/logo/ktv.png', 4.5, 1);

-- 美容美发类（categoryId = 6）
INSERT INTO `merchant` (`name`, `category_id`, `contact_person`, `contact_phone`, `address`, `longitude`, `latitude`, `business_hours`, `description`, `images`, `logo`, `rating`, `status`) VALUES
('尚美理发店', 6, '李师傅', '13800006001', '阳光花园小区底商A201', 116.482345, 39.912345, '09:00-21:00', '专业美发沙龙，剪发、染发、烫发、造型设计，价格实惠。', '["https://example.com/img/merchant19-1.jpg"]', 'https://example.com/logo/haircut.png', 4.6, 1),
('美丽人生美容院', 6, '张美容师', '13800006002', '阳光大道128号', 116.483456, 39.913456, '10:00-20:00', '高端美容会所，面部护理、身体SPA、抗衰养生，环境优雅。', '["https://example.com/img/merchant20-1.jpg"]', 'https://example.com/logo/beauty.png', 4.8, 1),
('美甲小屋', 6, '王店长', '13800006003', '阳光花园商业街', 116.484567, 39.914567, '10:00-20:00', '专业美甲服务，指甲彩绘、水晶甲、光疗甲，款式多样。', '["https://example.com/img/merchant21-1.jpg"]', 'https://example.com/logo/nail.png', 4.5, 1);

-- 家政服务类（categoryId = 7）
INSERT INTO `merchant` (`name`, `category_id`, `contact_person`, `contact_phone`, `address`, `longitude`, `latitude`, `business_hours`, `description`, `images`, `logo`, `rating`, `status`) VALUES
('阳光家政服务', 7, '刘阿姨', '13800007001', '阳光花园小区物业中心', 116.482456, 39.912456, '08:00-18:00', '专业家政服务，保洁、钟点工、月嫂、育婴师，信誉保障。', '["https://example.com/img/merchant22-1.jpg"]', 'https://example.com/logo/housekeeping.png', 4.7, 1),
('绿城物业公司', 7, '陈经理', '13800007002', '碧水路188号', 116.483567, 39.913567, '08:00-17:00', '专业物业保洁，小区清洁、装修保洁、开荒保洁，价格合理。', '["https://example.com/img/merchant23-1.jpg"]', 'https://example.com/logo/property.png', 4.4, 1);

-- 汽车服务类（categoryId = 8）
INSERT INTO `merchant` (`name`, `category_id`, `contact_person`, `contact_phone`, `address`, `longitude`, `latitude`, `business_hours`, `description`, `images`, `logo`, `rating`, `status`) VALUES
('阳光洗车行', 8, '赵老板', '13800008001', '阳光花园西门停车场', 116.482567, 39.912567, '08:00-19:00', '专业汽车清洗，普通洗车、精洗、打蜡、内饰清洁。', '["https://example.com/img/merchant24-1.jpg"]', 'https://example.com/logo/carwash.png', 4.5, 1),
('中石化加油站', 8, '钱站长', '13800008002', '阳光大道1000号', 116.483678, 39.913678, '00:00-24:00', '中国石化加油站，92#、95#、98#汽油，柴油，便利店。', '["https://example.com/img/merchant25-1.jpg"]', 'https://example.com/logo/gas.png', 4.6, 1),
('车友汽修店', 8, '孙师傅', '13800008003', '碧水路320号', 116.484789, 39.914789, '08:30-18:00', '专业汽车维修，保养、钣金喷漆、轮胎服务，配件齐全。', '["https://example.com/img/merchant26-1.jpg"]', 'https://example.com/logo/autorepair.png', 4.7, 1);

-- 完成
SELECT '周边服务测试数据添加完成！' AS message;
SELECT COUNT(*) AS total_merchants FROM merchant;
SELECT COUNT(*) AS total_categories FROM service_category;