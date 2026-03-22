-- 创建数据库
CREATE DATABASE IF NOT EXISTS seckill DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE seckill;

-- 创建秒杀商品表
CREATE TABLE IF NOT EXISTS seckill_product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(255) NOT NULL COMMENT '商品名称',
    stock INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    price DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '商品价格',
    start_time DATETIME NOT NULL COMMENT '秒杀开始时间',
    end_time DATETIME NOT NULL COMMENT '秒杀结束时间',
    version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志(0:未删除,1:已删除)'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='秒杀商品表';

-- 创建索引
CREATE INDEX idx_start_time ON seckill_product(start_time);
CREATE INDEX idx_end_time ON seckill_product(end_time);
CREATE INDEX idx_is_deleted ON seckill_product(is_deleted);

-- 插入初始测试数据
INSERT INTO seckill_product (name, stock, price, start_time, end_time, version) VALUES
('iPhone 15 Pro', 100, 5999.00, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 0),
('华为Mate 60 Pro', 50, 6999.00, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 0),
('小米14 Pro', 200, 3999.00, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 0);

-- 查询验证
SELECT * FROM seckill_product WHERE is_deleted = 0;
