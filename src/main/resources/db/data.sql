-- 初始化测试数据

USE seckill;

-- 插入测试商品数据
INSERT INTO seckill_product (id, name, description, price, original_price, stock, start_time, end_time, status, version) VALUES
(1, 'iPhone 15 Pro', '苹果最新旗舰手机，钛金属设计', 5999.00, 7999.00, 100, DATE_ADD(NOW(), INTERVAL -1 HOUR), DATE_ADD(NOW(), INTERVAL 23 HOUR), 1, 0),
(2, 'MacBook Pro 14', '专业级笔记本电脑，M3芯片', 12999.00, 14999.00, 50, DATE_ADD(NOW(), INTERVAL -1 HOUR), DATE_ADD(NOW(), INTERVAL 23 HOUR), 1, 0),
(3, 'AirPods Pro 2', '主动降噪无线耳机', 1499.00, 1899.00, 200, DATE_ADD(NOW(), INTERVAL -1 HOUR), DATE_ADD(NOW(), INTERVAL 23 HOUR), 1, 0),
(4, 'iPad Air 5', '轻薄便携平板电脑', 3999.00, 4799.00, 80, DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 2 DAY), 1, 0),
(5, 'Apple Watch Series 9', '智能手表，健康监测', 2499.00, 2999.00, 150, DATE_ADD(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 3 DAY), 0, 0);
