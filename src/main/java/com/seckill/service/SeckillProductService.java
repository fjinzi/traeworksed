package com.seckill.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.seckill.dto.SeckillProductDTO;
import com.seckill.entity.SeckillProduct;

import java.util.List;

public interface SeckillProductService extends IService<SeckillProduct> {
    
    /**
     * 新增秒杀商品
     */
    boolean addProduct(SeckillProductDTO productDTO);
    
    /**
     * 更新秒杀商品
     */
    boolean updateProduct(SeckillProductDTO productDTO);
    
    /**
     * 删除秒杀商品（逻辑删除）
     */
    boolean deleteProduct(Long id);
    
    /**
     * 根据ID查询商品
     */
    SeckillProduct getProductById(Long id);
    
    /**
     * 分页查询商品列表
     */
    Page<SeckillProduct> getProductPage(int pageNum, int pageSize);
    
    /**
     * 查询所有秒杀商品
     */
    List<SeckillProduct> getAllProducts();
    
    /**
     * 同步商品数据到Redis
     */
    void syncProductToRedis(Long productId);
    
    /**
     * 同步所有商品到Redis
     */
    void syncAllProductsToRedis();
    
    /**
     * 从Redis中删除商品缓存
     */
    void removeProductFromRedis(Long productId);
}
