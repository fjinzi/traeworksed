package com.seckill.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SeckillProductDTO {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stock;
    private String startTime;
    private String endTime;
    private Integer status;
}
