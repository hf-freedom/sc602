package com.groupbuy.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class DeliveryBatch {
    private String id;
    private String batchNo;
    private String communityId;
    private String communityName;
    private String leaderId;
    private String leaderName;
    private List<String> orderIds;
    private Integer orderCount;
    private LocalDateTime deliveryTime;
    private Boolean leaderConfirmed;
    private LocalDateTime leaderConfirmTime;
    private LocalDateTime createTime;
}