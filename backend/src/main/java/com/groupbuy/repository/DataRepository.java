package com.groupbuy.repository;

import com.groupbuy.entity.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DataRepository {

    public final Map<String, User> users = new ConcurrentHashMap<>();
    public final Map<String, Leader> leaders = new ConcurrentHashMap<>();
    public final Map<String, Community> communities = new ConcurrentHashMap<>();
    public final Map<String, Product> products = new ConcurrentHashMap<>();
    public final Map<String, GroupBuyActivity> activities = new ConcurrentHashMap<>();
    public final Map<String, Order> orders = new ConcurrentHashMap<>();
    public final Map<String, DeliveryBatch> deliveryBatches = new ConcurrentHashMap<>();
    public final Map<String, ExceptionOrder> exceptionOrders = new ConcurrentHashMap<>();
    public final Map<String, DailyStatistics> dailyStatistics = new ConcurrentHashMap<>();

    public List<Order> getOrdersByLeaderId(String leaderId) {
        List<Order> result = new ArrayList<>();
        for (Order order : orders.values()) {
            if (leaderId.equals(order.getLeaderId())) {
                result.add(order);
            }
        }
        return result;
    }

    public List<Order> getOrdersByActivityId(String activityId) {
        List<Order> result = new ArrayList<>();
        for (Order order : orders.values()) {
            if (activityId.equals(order.getActivityId())) {
                result.add(order);
            }
        }
        return result;
    }

    public List<DeliveryBatch> getDeliveryBatchesByLeaderId(String leaderId) {
        List<DeliveryBatch> result = new ArrayList<>();
        for (DeliveryBatch batch : deliveryBatches.values()) {
            if (leaderId.equals(batch.getLeaderId())) {
                result.add(batch);
            }
        }
        return result;
    }
}