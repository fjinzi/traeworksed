package com.seckill.controller;

import com.seckill.dto.SeckillProductDTO;
import com.seckill.entity.SeckillProduct;
import com.seckill.service.SeckillProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/admin/product")
public class SeckillProductController {

    @Autowired
    private SeckillProductService seckillProductService;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = new DateTimeFormatterBuilder()
            .appendPattern("yyyy-MM-dd['T'][ ]HH:mm[:ss]")
            .parseDefaulting(ChronoField.SECOND_OF_MINUTE, 0)
            .toFormatter();

    private SeckillProduct convertToEntity(SeckillProductDTO dto) {
        SeckillProduct product = new SeckillProduct();
        product.setId(dto.getId());
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setOriginalPrice(dto.getOriginalPrice());
        product.setStock(dto.getStock());
        product.setStatus(dto.getStatus());

        if (dto.getStartTime() != null && !dto.getStartTime().isEmpty()) {
            product.setStartTime(LocalDateTime.parse(dto.getStartTime(), DATE_TIME_FORMATTER));
        }
        if (dto.getEndTime() != null && !dto.getEndTime().isEmpty()) {
            product.setEndTime(LocalDateTime.parse(dto.getEndTime(), DATE_TIME_FORMATTER));
        }

        return product;
    }

    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> list(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<SeckillProduct> products;
            if (status != null) {
                products = seckillProductService.getProductsByStatus(status);
            } else {
                products = seckillProductService.list();
            }

            if (keyword != null && !keyword.isEmpty()) {
                products = products.stream()
                        .filter(p -> p.getName() != null && p.getName().contains(keyword))
                        .toList();
            }

            result.put("success", true);
            result.put("data", products);
            result.put("total", products.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("获取商品列表失败", e);
            result.put("success", false);
            result.put("message", "获取商品列表失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    @GetMapping("/active")
    public ResponseEntity<Map<String, Object>> getActiveProducts() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<SeckillProduct> products = seckillProductService.getActiveProducts();
            result.put("success", true);
            result.put("data", products);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("获取活动商品失败", e);
            result.put("success", false);
            result.put("message", "获取活动商品失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            SeckillProduct product = seckillProductService.getById(id);
            if (product == null) {
                result.put("success", false);
                result.put("message", "商品不存在");
                return ResponseEntity.ok(result);
            }
            result.put("success", true);
            result.put("data", product);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("获取商品详情失败, id: {}", id, e);
            result.put("success", false);
            result.put("message", "获取商品详情失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> add(@RequestBody SeckillProductDTO dto) {
        Map<String, Object> result = new HashMap<>();
        try {
            if (dto.getName() == null || dto.getName().trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "商品名称不能为空");
                return ResponseEntity.ok(result);
            }
            if (dto.getPrice() == null || dto.getPrice().doubleValue() <= 0) {
                result.put("success", false);
                result.put("message", "秒杀价格必须大于0");
                return ResponseEntity.ok(result);
            }
            if (dto.getStock() == null || dto.getStock() < 0) {
                result.put("success", false);
                result.put("message", "库存不能为负数");
                return ResponseEntity.ok(result);
            }
            if (dto.getStartTime() == null || dto.getStartTime().isEmpty() ||
                    dto.getEndTime() == null || dto.getEndTime().isEmpty()) {
                result.put("success", false);
                result.put("message", "开始时间和结束时间不能为空");
                return ResponseEntity.ok(result);
            }

            SeckillProduct product = convertToEntity(dto);

            if (product.getStartTime().isAfter(product.getEndTime())) {
                result.put("success", false);
                result.put("message", "开始时间不能晚于结束时间");
                return ResponseEntity.ok(result);
            }

            boolean saved = seckillProductService.addProduct(product);
            if (saved) {
                result.put("success", true);
                result.put("message", "商品添加成功");
                result.put("data", product);
            } else {
                result.put("success", false);
                result.put("message", "商品添加失败");
            }
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("添加商品失败", e);
            result.put("success", false);
            result.put("message", "添加商品失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(@PathVariable Long id, @RequestBody SeckillProductDTO dto) {
        Map<String, Object> result = new HashMap<>();
        try {
            dto.setId(id);

            if (dto.getName() != null && dto.getName().trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "商品名称不能为空");
                return ResponseEntity.ok(result);
            }
            if (dto.getPrice() != null && dto.getPrice().doubleValue() <= 0) {
                result.put("success", false);
                result.put("message", "秒杀价格必须大于0");
                return ResponseEntity.ok(result);
            }
            if (dto.getStock() != null && dto.getStock() < 0) {
                result.put("success", false);
                result.put("message", "库存不能为负数");
                return ResponseEntity.ok(result);
            }

            SeckillProduct product = convertToEntity(dto);

            if (product.getStartTime() != null && product.getEndTime() != null
                    && product.getStartTime().isAfter(product.getEndTime())) {
                result.put("success", false);
                result.put("message", "开始时间不能晚于结束时间");
                return ResponseEntity.ok(result);
            }

            boolean updated = seckillProductService.updateProduct(product);
            if (updated) {
                result.put("success", true);
                result.put("message", "商品更新成功");
            } else {
                result.put("success", false);
                result.put("message", "商品更新失败，可能商品不存在或已被修改");
            }
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("更新商品失败, id: {}", id, e);
            result.put("success", false);
            result.put("message", "更新商品失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean deleted = seckillProductService.deleteProduct(id);
            if (deleted) {
                result.put("success", true);
                result.put("message", "商品删除成功");
            } else {
                result.put("success", false);
                result.put("message", "商品删除失败，可能商品不存在");
            }
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("删除商品失败, id: {}", id, e);
            result.put("success", false);
            result.put("message", "删除商品失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    @PostMapping("/sync/{id}")
    public ResponseEntity<Map<String, Object>> syncToRedis(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean synced = seckillProductService.syncToRedis(id);
            if (synced) {
                result.put("success", true);
                result.put("message", "商品同步到Redis成功");
            } else {
                result.put("success", false);
                result.put("message", "商品同步到Redis失败");
            }
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("同步商品到Redis失败, id: {}", id, e);
            result.put("success", false);
            result.put("message", "同步失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    @PostMapping("/sync-all")
    public ResponseEntity<Map<String, Object>> syncAllToRedis() {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean synced = seckillProductService.syncAllToRedis();
            if (synced) {
                result.put("success", true);
                result.put("message", "所有商品同步到Redis成功");
            } else {
                result.put("success", false);
                result.put("message", "同步失败");
            }
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("同步所有商品到Redis失败", e);
            result.put("success", false);
            result.put("message", "同步失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }
}
