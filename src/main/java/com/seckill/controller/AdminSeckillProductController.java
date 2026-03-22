package com.seckill.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seckill.dto.SeckillProductDTO;
import com.seckill.entity.SeckillProduct;
import com.seckill.service.SeckillProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class AdminSeckillProductController {

    private final SeckillProductService seckillProductService;

    /**
     * 新增秒杀商品
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> addProduct(@Valid @RequestBody SeckillProductDTO productDTO) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = seckillProductService.addProduct(productDTO);
            if (success) {
                result.put("success", true);
                result.put("message", "新增商品成功");
                return ResponseEntity.ok(result);
            } else {
                result.put("success", false);
                result.put("message", "新增商品失败");
                return ResponseEntity.badRequest().body(result);
            }
        } catch (Exception e) {
            log.error("新增商品异常", e);
            result.put("success", false);
            result.put("message", "新增商品失败：" + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 更新秒杀商品
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody SeckillProductDTO productDTO) {
        Map<String, Object> result = new HashMap<>();
        try {
            productDTO.setId(id);
            boolean success = seckillProductService.updateProduct(productDTO);
            if (success) {
                result.put("success", true);
                result.put("message", "更新商品成功");
                return ResponseEntity.ok(result);
            } else {
                result.put("success", false);
                result.put("message", "更新商品失败，商品不存在");
                return ResponseEntity.badRequest().body(result);
            }
        } catch (Exception e) {
            log.error("更新商品异常", e);
            result.put("success", false);
            result.put("message", "更新商品失败：" + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 删除秒杀商品（逻辑删除）
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteProduct(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = seckillProductService.deleteProduct(id);
            if (success) {
                result.put("success", true);
                result.put("message", "删除商品成功");
                return ResponseEntity.ok(result);
            } else {
                result.put("success", false);
                result.put("message", "删除商品失败，商品不存在");
                return ResponseEntity.badRequest().body(result);
            }
        } catch (Exception e) {
            log.error("删除商品异常", e);
            result.put("success", false);
            result.put("message", "删除商品失败：" + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 根据ID查询商品详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getProductById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            SeckillProduct product = seckillProductService.getProductById(id);
            if (product != null) {
                result.put("success", true);
                result.put("data", product);
                return ResponseEntity.ok(result);
            } else {
                result.put("success", false);
                result.put("message", "商品不存在");
                return ResponseEntity.badRequest().body(result);
            }
        } catch (Exception e) {
            log.error("查询商品异常", e);
            result.put("success", false);
            result.put("message", "查询商品失败：" + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 分页查询商品列表
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getProductPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Map<String, Object> result = new HashMap<>();
        try {
            Page<SeckillProduct> page = seckillProductService.getProductPage(pageNum, pageSize);
            result.put("success", true);
            result.put("data", page.getRecords());
            result.put("total", page.getTotal());
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("查询商品列表异常", e);
            result.put("success", false);
            result.put("message", "查询商品列表失败：" + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 查询所有商品列表
     */
    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllProducts() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<SeckillProduct> products = seckillProductService.getAllProducts();
            result.put("success", true);
            result.put("data", products);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("查询所有商品异常", e);
            result.put("success", false);
            result.put("message", "查询所有商品失败：" + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 同步单个商品到Redis
     */
    @PostMapping("/{id}/sync")
    public ResponseEntity<Map<String, Object>> syncProductToRedis(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            seckillProductService.syncProductToRedis(id);
            result.put("success", true);
            result.put("message", "同步商品到Redis成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("同步商品到Redis异常", e);
            result.put("success", false);
            result.put("message", "同步商品到Redis失败：" + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * 同步所有商品到Redis
     */
    @PostMapping("/sync-all")
    public ResponseEntity<Map<String, Object>> syncAllProductsToRedis() {
        Map<String, Object> result = new HashMap<>();
        try {
            seckillProductService.syncAllProductsToRedis();
            result.put("success", true);
            result.put("message", "同步所有商品到Redis成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("同步所有商品到Redis异常", e);
            result.put("success", false);
            result.put("message", "同步所有商品到Redis失败：" + e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }
}
