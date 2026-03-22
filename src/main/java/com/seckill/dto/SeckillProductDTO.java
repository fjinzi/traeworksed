package com.seckill.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SeckillProductDTO {
    private Long id;
    
    @NotBlank(message = "商品名称不能为空")
    private String name;
    
    @NotNull(message = "库存不能为空")
    private Integer stock;
    
    @NotNull(message = "价格不能为空")
    private BigDecimal price;
    
    @NotNull(message = "秒杀开始时间不能为空")
    private LocalDateTime startTime;
    
    @NotNull(message = "秒杀结束时间不能为空")
    private LocalDateTime endTime;
}
