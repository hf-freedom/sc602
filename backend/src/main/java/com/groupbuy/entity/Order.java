package com.groupbuy.entity;

import com.groupbuy.enums.OrderStatus;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Order {
    private String id;
    private String orderNo;
    private String userId;
    private String userName;
    private String userPhone;
    private String activityId;
    private String productId;
    private String productName;
    private String leaderId;
    private String leaderName;
    private String communityId;
    private String communityName;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private String pickUpCode;
    private OrderStatus status;
    private Boolean verified;
    private LocalDateTime payTime;
    private LocalDateTime verifyTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}