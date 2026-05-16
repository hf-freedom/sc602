package com.groupbuy.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DailyStatistics {
    private String id;
    private LocalDate statisticsDate;
    private Integer totalOrders;
    private Integer groupFormedOrders;
    private Integer refundedOrders;
    private Integer verifiedOrders;
    private BigDecimal groupFormRate;
    private BigDecimal refundRate;
    private BigDecimal leaderFulfillmentRate;
    private LocalDate createTime;
}