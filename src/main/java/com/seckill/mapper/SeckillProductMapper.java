package com.seckill.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.seckill.entity.SeckillProduct;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface SeckillProductMapper extends BaseMapper<SeckillProduct> {

    @Select("SELECT * FROM seckill_product WHERE status = 1 AND start_time <= NOW() AND end_time >= NOW()")
    List<SeckillProduct> selectActiveProducts();

    @Select("SELECT * FROM seckill_product WHERE status = #{status}")
    List<SeckillProduct> selectByStatus(@Param("status") Integer status);

    @Update("UPDATE seckill_product SET stock = stock - #{quantity}, version = version + 1 " +
            "WHERE id = #{productId} AND stock >= #{quantity} AND version = #{version}")
    int reduceStock(@Param("productId") Long productId, @Param("quantity") Integer quantity, @Param("version") Integer version);
}
