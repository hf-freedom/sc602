package com.groupbuy.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Product {
    private String id;
    private String name;
    private String description;
    private String image;
    private BigDecimal price;
    private BigDecimal groupBuyPrice;
    private Integer stock;
    private Integer lockedStock;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}