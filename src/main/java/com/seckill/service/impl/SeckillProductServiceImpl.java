package com.seckill.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.seckill.dto.SeckillProductDTO;
import com.seckill.entity.SeckillProduct;
import com.seckill.mapper.SeckillProductMapper;
import com.seckill.service.SeckillProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeckillProductServiceImpl extends ServiceImpl<SeckillProductMapper, SeckillProduct> implements SeckillProductService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String PRODUCT_KEY_PREFIX = "seckill:product:";
    private static final String STOCK_KEY_PREFIX = "seckill:stock:";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addProduct(SeckillProductDTO productDTO) {
        SeckillProduct product = new SeckillProduct();
        BeanUtils.copyProperties(productDTO, product);
        product.setVersion(0);
        product.setIsDeleted(0);
        
        boolean success = save(product);
        if (success) {
            syncProductToRedis(product.getId());
            log.info("新增秒杀商品成功，productId: {}", product.getId());
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProduct(SeckillProductDTO productDTO) {
        SeckillProduct product = getById(productDTO.getId());
        if (product == null) {
            log.warn("更新商品失败，商品不存在，productId: {}", productDTO.getId());
            return false;
        }
        
        BeanUtils.copyProperties(productDTO, product);
        boolean success = updateById(product);
        if (success) {
            syncProductToRedis(product.getId());
            log.info("更新秒杀商品成功，productId: {}", product.getId());
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteProduct(Long id) {
        boolean success = removeById(id);
        if (success) {
            removeProductFromRedis(id);
            log.info("删除秒杀商品成功，productId: {}", id);
        }
        return success;
    }

    @Override
    public SeckillProduct getProductById(Long id) {
        return getById(id);
    }

    @Override
    public Page<SeckillProduct> getProductPage(int pageNum, int pageSize) {
        Page<SeckillProduct> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SeckillProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SeckillProduct::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public List<SeckillProduct> getAllProducts() {
        return list();
    }

    @Override
    public void syncProductToRedis(Long productId) {
        SeckillProduct product = getById(productId);
        if (product != null) {
            String productKey = PRODUCT_KEY_PREFIX + productId;
            String stockKey = STOCK_KEY_PREFIX + productId;
            
            redisTemplate.opsForValue().set(productKey, product, 24, TimeUnit.HOURS);
            redisTemplate.opsForValue().set(stockKey, product.getStock(), 24, TimeUnit.HOURS);
            
            log.info("同步商品到Redis成功，productId: {}", productId);
        }
    }

    @Override
    public void syncAllProductsToRedis() {
        List<SeckillProduct> products = list();
        for (SeckillProduct product : products) {
            syncProductToRedis(product.getId());
        }
        log.info("同步所有商品到Redis成功，共同步{}个商品", products.size());
    }

    @Override
    public void removeProductFromRedis(Long productId) {
        String productKey = PRODUCT_KEY_PREFIX + productId;
        String stockKey = STOCK_KEY_PREFIX + productId;
        
        redisTemplate.delete(productKey);
        redisTemplate.delete(stockKey);
        
        log.info("从Redis删除商品缓存成功，productId: {}", productId);
    }
}
