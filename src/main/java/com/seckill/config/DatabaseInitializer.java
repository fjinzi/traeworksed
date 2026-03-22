package com.seckill.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseInitializer {

    private final JdbcTemplate jdbcTemplate;

    @PostConstruct
    public void init() {
        try {
            // 删除旧表重新创建
            dropTableIfExists();
            // 创建新表
            createSeckillProductTable();
            // 插入初始测试数据
            insertInitialData();
            log.info("数据库表初始化完成");
        } catch (Exception e) {
            log.error("数据库表初始化失败", e);
        }
    }

    private void dropTableIfExists() {
        String sql = "DROP TABLE IF EXISTS seckill_product";
        jdbcTemplate.execute(sql);
        log.info("旧表已删除（如果存在）");
    }

    private void createSeckillProductTable() {
        String sql = """
            CREATE TABLE seckill_product (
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
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
            """;
        jdbcTemplate.execute(sql);
        log.info("表创建成功");
    }

    private void insertInitialData() {
        String insertSql = """
            INSERT INTO seckill_product (name, stock, price, start_time, end_time, version) VALUES
            ('iPhone 15 Pro', 100, 5999.00, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 0),
            ('华为Mate 60 Pro', 50, 6999.00, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 0),
            ('小米14 Pro', 200, 3999.00, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 0);
            """;
        jdbcTemplate.update(insertSql);
        log.info("初始测试数据插入完成");
    }
}
