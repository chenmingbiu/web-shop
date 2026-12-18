-- ============================================================
-- web-shop 初始化种子数据
-- 前置：先执行 schema.sql
-- 用法：mysql -u root -p web_shop < seed.sql
--
-- 测试账户（BCrypt 哈希由 jBCrypt 生成，明文不落库）：
--   管理员 admin / Admin@2026
--   顾客   alice / Alice@2026
--   顾客   bob   / Bob@2026
-- ============================================================

USE web_shop;
SET NAMES utf8mb4;

-- ------------------------------------------------------------
-- 用户
-- ------------------------------------------------------------
INSERT INTO users (id, username, email, password_hash, role) VALUES
(1, 'admin', 'admin@webshop.local', '$2a$10$VCcfxHz3aKmRC6jjeeT//OB81jc3i0QWNBY24Zt703E7FS7wtrzuC', 'admin'),
(2, 'alice', 'alice@example.com',   '$2a$10$f6dHBxF2MJwJ6eIJdMnI7uONI5PUynvVGDBpOb14iKPVHC2oNAZdK', 'customer'),
(3, 'bob',   'bob@example.com',     '$2a$10$TEpLaPYfmh5bwzVBXpbXX.8dYSwDcfehtXpIuZk7obhoN5HJuuaNO', 'customer');

-- ------------------------------------------------------------
-- 收货地址（演示数据）
-- ------------------------------------------------------------
INSERT INTO addresses (user_id, receiver, phone, province, city, detail, is_default) VALUES
(2, '林晓雨', '13800000001', '广东省', '广州市', '番禺区大学城外环东路 382 号', 1),
(3, '陈子墨', '13800000002', '江西省', '新余市', '渝水区仰天岗大道 1 号', 1);

-- ------------------------------------------------------------
-- 分类
-- ------------------------------------------------------------
INSERT INTO categories (id, name, sort_order) VALUES
(1, '数码电子', 1),
(2, '家居日用', 2),
(3, '图书文具', 3),
(4, '服饰配件', 4),
(5, '食品饮料', 5);

-- ------------------------------------------------------------
-- 商品
-- ------------------------------------------------------------
INSERT INTO products (id, category_id, name, description, price, stock, image_url, status) VALUES
(1,  1, '无线蓝牙耳机 Pro', '主动降噪，单次续航 8 小时，充电盒总续航 32 小时。', 299.00, 120, 'static/img/products/earbuds.svg', 'on_sale'),
(2,  1, '便携充电宝 20000mAh', '双向快充 22.5W，自带 Type-C 线与数显电量。', 129.00, 200, 'static/img/products/powerbank.svg', 'on_sale'),
(3,  1, '87 键机械键盘', '热插拔轴体，PBT 键帽，Type-C 有线连接。', 359.00, 60, 'static/img/products/keyboard.svg', 'on_sale'),
(4,  1, '智能手环 5 代', '心率血氧监测，50 米防水，14 天续航。', 199.00, 80, 'static/img/products/smartband.svg', 'on_sale'),
(5,  2, '北欧风陶瓷马克杯', '400ml 大容量，简约哑光釉面，可进微波炉。', 39.90, 300, 'static/img/products/mug.svg', 'on_sale'),
(6,  2, '记忆棉护颈枕', '慢回弹记忆棉，人体工学曲线，枕套可拆洗。', 89.00, 150, 'static/img/products/pillow.svg', 'on_sale'),
(7,  2, '香薰加湿器 300ml', '静音雾化，七彩呼吸灯，缺水自动断电。', 119.00, 90, 'static/img/products/humidifier.svg', 'on_sale'),
(8,  2, '棉麻收纳篮', '可折叠，带提手，换季衣物与杂物收纳。', 45.00, 100, 'static/img/products/basket.svg', 'on_sale'),
(9,  3, '《Java 编程思想（第 4 版）》', '经典 Java 教材，深入面向对象与并发编程。', 108.00, 50, 'static/img/products/java-book.svg', 'on_sale'),
(10, 3, '《计算机网络：自顶向下方法》', '从应用层出发的计算机网络经典教材。', 89.00, 40, 'static/img/products/network-book.svg', 'on_sale'),
(11, 3, 'A5 活页手账本', '80g 道林纸，100 张内页，六孔活页可替换。', 29.90, 250, 'static/img/products/notebook.svg', 'on_sale'),
(12, 3, '按动中性笔 0.5mm（12 支装）', '速干墨水，书写顺滑，黑色盒装。', 18.80, 500, 'static/img/products/pens.svg', 'on_sale'),
(13, 4, '纯棉圆领 T 恤', '220g 精梳棉，落肩版型，白色 M/L/XL。', 59.00, 200, 'static/img/products/tshirt.svg', 'on_sale'),
(14, 4, '帆布双肩包', '加厚帆布，15.6 英寸电脑隔层，防泼水。', 139.00, 100, 'static/img/products/backpack.svg', 'on_sale'),
(15, 4, '水洗棉棒球帽', '经典弯檐，帽围可调节，男女同款。', 49.00, 150, 'static/img/products/cap.svg', 'on_sale'),
(16, 5, '明前龙井茶叶礼盒 250g', '核心产区早春嫩芽，手工炒制，礼盒装。', 168.00, 60, 'static/img/products/tea.svg', 'on_sale'),
(17, 5, '挂耳咖啡（10 包）', '中度烘焙阿拉比卡，独立充氮包装。', 49.90, 200, 'static/img/products/coffee.svg', 'on_sale'),
(18, 5, '每日坚果（30 包）', '六种坚果果干，成人每日营养搭配。', 99.00, 120, 'static/img/products/nuts.svg', 'on_sale');
