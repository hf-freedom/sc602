package com.groupbuy.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class GroupBuyActivity {
    private String id;
    private String productId;
    private String productName;
    private BigDecimal groupBuyPrice;
    private Integer minGroupSize;
    private Integer currentGroupSize;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}