package com.seckill.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.seckill.entity.SeckillProduct;

import java.util.List;

public interface SeckillProductService extends IService<SeckillProduct> {

    List<SeckillProduct> getActiveProducts();

    List<SeckillProduct> getProductsByStatus(Integer status);

    boolean addProduct(SeckillProduct product);

    boolean updateProduct(SeckillProduct product);

    boolean deleteProduct(Long id);

    boolean syncToRedis(Long productId);

    boolean syncAllToRedis();

    boolean deleteFromRedis(Long productId);
}
