package com.seckill.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.seckill.entity.SeckillProduct;
import com.seckill.mapper.SeckillProductMapper;
import com.seckill.service.SeckillProductService;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class SeckillProductServiceImpl extends ServiceImpl<SeckillProductMapper, SeckillProduct> implements SeckillProductService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private RedissonClient redissonClient;

    private static final String PRODUCT_KEY_PREFIX = "seckill:product:";
    private static final String STOCK_KEY_PREFIX = "seckill:stock:";
    private static final String LOCK_KEY_PREFIX = "seckill:lock:product:";

    @Override
    public List<SeckillProduct> getActiveProducts() {
        return baseMapper.selectActiveProducts();
    }

    @Override
    public List<SeckillProduct> getProductsByStatus(Integer status) {
        return baseMapper.selectByStatus(status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addProduct(SeckillProduct product) {
        String lockKey = LOCK_KEY_PREFIX + "add";
        RLock lock = redissonClient.getLock(lockKey);
        try {
            boolean locked = lock.tryLock(5, 30, TimeUnit.SECONDS);
            if (!locked) {
                log.error("获取添加商品锁失败");
                return false;
            }

            product.setId(null);
            product.setVersion(0);
            boolean saved = save(product);

            if (saved) {
                syncToRedis(product.getId());
                log.info("添加商品成功并同步到Redis, productId: {}", product.getId());
            }
            return saved;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("添加商品被中断", e);
            return false;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProduct(SeckillProduct product) {
        if (product.getId() == null) {
            return false;
        }

        String lockKey = LOCK_KEY_PREFIX + product.getId();
        RLock lock = redissonClient.getLock(lockKey);
        try {
            boolean locked = lock.tryLock(5, 30, TimeUnit.SECONDS);
            if (!locked) {
                log.error("获取更新商品锁失败, productId: {}", product.getId());
                return false;
            }

            SeckillProduct existingProduct = getById(product.getId());
            if (existingProduct == null) {
                log.warn("商品不存在, productId: {}", product.getId());
                return false;
            }

            product.setVersion(existingProduct.getVersion());
            boolean updated = updateById(product);

            if (updated) {
                syncToRedis(product.getId());
                log.info("更新商品成功并同步到Redis, productId: {}", product.getId());
            }
            return updated;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("更新商品被中断", e);
            return false;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteProduct(Long id) {
        String lockKey = LOCK_KEY_PREFIX + id;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            boolean locked = lock.tryLock(5, 30, TimeUnit.SECONDS);
            if (!locked) {
                log.error("获取删除商品锁失败, productId: {}", id);
                return false;
            }

            boolean removed = removeById(id);

            if (removed) {
                deleteFromRedis(id);
                log.info("删除商品成功并从Redis移除, productId: {}", id);
            }
            return removed;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("删除商品被中断", e);
            return false;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    public boolean syncToRedis(Long productId) {
        try {
            SeckillProduct product = getById(productId);
            if (product == null) {
                log.warn("商品不存在, productId: {}", productId);
                return false;
            }

            String productKey = PRODUCT_KEY_PREFIX + productId;
            String stockKey = STOCK_KEY_PREFIX + productId;

            redisTemplate.opsForValue().set(productKey, product, Duration.ofDays(1));
            redisTemplate.opsForValue().set(stockKey, product.getStock(), Duration.ofDays(1));

            log.info("商品同步到Redis成功, productId: {}, stock: {}", productId, product.getStock());
            return true;
        } catch (Exception e) {
            log.error("同步商品到Redis失败, productId: {}", productId, e);
            return false;
        }
    }

    @Override
    public boolean syncAllToRedis() {
        try {
            List<SeckillProduct> products = list();
            for (SeckillProduct product : products) {
                syncToRedis(product.getId());
            }
            log.info("所有商品同步到Redis完成, 共 {} 个商品", products.size());
            return true;
        } catch (Exception e) {
            log.error("同步所有商品到Redis失败", e);
            return false;
        }
    }

    @Override
    public boolean deleteFromRedis(Long productId) {
        try {
            String productKey = PRODUCT_KEY_PREFIX + productId;
            String stockKey = STOCK_KEY_PREFIX + productId;

            redisTemplate.delete(productKey);
            redisTemplate.delete(stockKey);
            redisTemplate.delete("seckill:purchased:" + productId + ":*");

            log.info("商品从Redis移除成功, productId: {}", productId);
            return true;
        } catch (Exception e) {
            log.error("从Redis移除商品失败, productId: {}", productId, e);
            return false;
        }
    }
}
