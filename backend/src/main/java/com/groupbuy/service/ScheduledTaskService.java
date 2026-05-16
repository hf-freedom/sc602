package com.groupbuy.service;

import com.groupbuy.entity.DailyStatistics;
import com.groupbuy.entity.GroupBuyActivity;
import com.groupbuy.entity.Order;
import com.groupbuy.entity.Product;
import com.groupbuy.enums.ActivityStatus;
import com.groupbuy.enums.OrderStatus;
import com.groupbuy.repository.DataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ScheduledTaskService {

    @Autowired
    private DataRepository repository;

    @Scheduled(cron = "0 0 * * * ?")
    public void processFailedGroupBuyRefunds() {
        LocalDateTime now = LocalDateTime.now();

        for (GroupBuyActivity activity : repository.activities.values()) {
            if ("ONGOING".equals(activity.getStatus()) && now.isAfter(activity.getEndTime())) {
                if (activity.getCurrentGroupSize() < activity.getMinGroupSize()) {
                    activity.setStatus("FAILED");
                    activity.setUpdateTime(now);

                    List<Order> activityOrders = repository.getOrdersByActivityId(activity.getId());
                    for (Order order : activityOrders) {
                        if (OrderStatus.PAID.equals(order.getStatus()) || OrderStatus.GROUP_FORMED.equals(order.getStatus())) {
                            order.setStatus(OrderStatus.REFUNDING);
                            order.setUpdateTime(now);

                            Product product = repository.products.get(order.getProductId());
                            if (product != null) {
                                product.setLockedStock(Math.max(0, product.getLockedStock() - order.getQuantity()));
                                product.setUpdateTime(now);
                            }

                            order.setStatus(OrderStatus.REFUNDED);
                            order.setUpdateTime(now);
                        }
                    }
                } else {
                    activity.setStatus("FINISHED");
                    activity.setUpdateTime(now);
                }
            }
        }
    }

    @Scheduled(cron = "0 0 2 * * ?")
    public void generateDailyStatistics() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        LocalDateTime startOfDay = yesterday.atStartOfDay();
        LocalDateTime endOfDay = yesterday.atTime(23, 59, 59);

        List<Order> dayOrders = new ArrayList<>();
        for (Order order : repository.orders.values()) {
            if (!order.getCreateTime().isBefore(startOfDay) && !order.getCreateTime().isAfter(endOfDay)) {
                dayOrders.add(order);
            }
        }

        int totalOrders = dayOrders.size();
        int groupFormedOrders = 0;
        int refundedOrders = 0;
        int verifiedOrders = 0;

        for (Order order : dayOrders) {
            if (order.getStatus() == OrderStatus.GROUP_FORMED ||
                    order.getStatus() == OrderStatus.WAITING_DELIVERY ||
                    order.getStatus() == OrderStatus.WAITING_PICKUP ||
                    order.getStatus() == OrderStatus.VERIFIED) {
                groupFormedOrders++;
            }
            if (order.getStatus() == OrderStatus.REFUNDED) {
                refundedOrders++;
            }
            if (order.getStatus() == OrderStatus.VERIFIED) {
                verifiedOrders++;
            }
        }

        BigDecimal groupFormRate = totalOrders > 0 ?
                new BigDecimal(groupFormedOrders).divide(new BigDecimal(totalOrders), 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100")) : BigDecimal.ZERO;

        BigDecimal refundRate = totalOrders > 0 ?
                new BigDecimal(refundedOrders).divide(new BigDecimal(totalOrders), 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100")) : BigDecimal.ZERO;

        long totalLeaderOrders = dayOrders.stream().filter(o -> o.getLeaderId() != null).count();
        long verifiedLeaderOrders = dayOrders.stream()
                .filter(o -> o.getStatus() == OrderStatus.VERIFIED).count();

        BigDecimal leaderFulfillmentRate = totalLeaderOrders > 0 ?
                new BigDecimal(verifiedLeaderOrders).divide(new BigDecimal(totalLeaderOrders), 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100")) : BigDecimal.ZERO;

        DailyStatistics stats = new DailyStatistics();
        stats.setId(UUID.randomUUID().toString());
        stats.setStatisticsDate(yesterday);
        stats.setTotalOrders(totalOrders);
        stats.setGroupFormedOrders(groupFormedOrders);
        stats.setRefundedOrders(refundedOrders);
        stats.setVerifiedOrders(verifiedOrders);
        stats.setGroupFormRate(groupFormRate);
        stats.setRefundRate(refundRate);
        stats.setLeaderFulfillmentRate(leaderFulfillmentRate);
        stats.setCreateTime(LocalDate.now());

        repository.dailyStatistics.put(stats.getId(), stats);
    }

    public List<DailyStatistics> getAllStatistics() {
        return new ArrayList<>(repository.dailyStatistics.values());
    }

    public Map<String, Object> triggerRefundTask() {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> refundedOrders = new ArrayList<>();
        List<String> failedActivities = new ArrayList<>();
        
        LocalDateTime now = LocalDateTime.now();

        for (GroupBuyActivity activity : repository.activities.values()) {
            if ("ONGOING".equals(activity.getStatus()) && now.isAfter(activity.getEndTime())) {
                if (activity.getCurrentGroupSize() < activity.getMinGroupSize()) {
                    activity.setStatus("FAILED");
                    activity.setUpdateTime(now);
                    failedActivities.add(activity.getProductName());

                    List<Order> activityOrders = repository.getOrdersByActivityId(activity.getId());
                    for (Order order : activityOrders) {
                        if (OrderStatus.PAID.equals(order.getStatus()) || OrderStatus.GROUP_FORMED.equals(order.getStatus())) {
                            order.setStatus(OrderStatus.REFUNDING);
                            order.setUpdateTime(now);

                            Product product = repository.products.get(order.getProductId());
                            if (product != null) {
                                product.setLockedStock(Math.max(0, product.getLockedStock() - order.getQuantity()));
                                product.setUpdateTime(now);
                            }

                            order.setStatus(OrderStatus.REFUNDED);
                            order.setUpdateTime(now);
                            
                            Map<String, Object> orderInfo = new HashMap<>();
                            orderInfo.put("orderNo", order.getOrderNo());
                            orderInfo.put("userName", order.getUserName());
                            orderInfo.put("productName", order.getProductName());
                            orderInfo.put("quantity", order.getQuantity());
                            orderInfo.put("refundAmount", order.getTotalAmount());
                            refundedOrders.add(orderInfo);
                        }
                    }
                } else {
                    activity.setStatus("FINISHED");
                    activity.setUpdateTime(now);
                }
            }
        }
        
        result.put("refundedOrders", refundedOrders);
        result.put("failedActivities", failedActivities);
        result.put("refundCount", refundedOrders.size());
        result.put("failedActivityCount", failedActivities.size());
        return result;
    }

    public void triggerStatisticsTask() {
        generateDailyStatistics();
    }
}