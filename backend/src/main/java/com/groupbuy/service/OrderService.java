package com.groupbuy.service;

import com.groupbuy.entity.*;
import com.groupbuy.enums.ActivityStatus;
import com.groupbuy.enums.OrderStatus;
import com.groupbuy.repository.DataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired
    private DataRepository repository;

    public Order createOrder(String userId, String activityId, String leaderId, Integer quantity) {
        User user = repository.users.get(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        GroupBuyActivity activity = repository.activities.get(activityId);
        if (activity == null) {
            throw new RuntimeException("团购活动不存在");
        }

        if (!"ONGOING".equals(activity.getStatus())) {
            throw new RuntimeException("团购活动已结束或未开始");
        }

        Product product = repository.products.get(activity.getProductId());
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }

        int availableStock = product.getStock() - product.getLockedStock();
        if (availableStock < quantity) {
            throw new RuntimeException("库存不足");
        }

        Leader leader = repository.leaders.get(leaderId);
        if (leader == null) {
            throw new RuntimeException("团长不存在");
        }

        Community community = repository.communities.get(leader.getCommunityId());

        Order order = new Order();
        order.setId(UUID.randomUUID().toString());
        order.setOrderNo("GB" + System.currentTimeMillis());
        order.setUserId(userId);
        order.setUserName(user.getName());
        order.setUserPhone(user.getPhone());
        order.setActivityId(activityId);
        order.setProductId(activity.getProductId());
        order.setProductName(activity.getProductName());
        order.setLeaderId(leaderId);
        order.setLeaderName(leader.getName());
        order.setCommunityId(community.getId());
        order.setCommunityName(community.getName());
        order.setQuantity(quantity);
        order.setUnitPrice(activity.getGroupBuyPrice());
        order.setTotalAmount(activity.getGroupBuyPrice().multiply(new BigDecimal(quantity)));
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setVerified(false);
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());

        repository.orders.put(order.getId(), order);
        return order;
    }

    public Map<String, Object> payOrder(String orderId) {
        Order order = repository.orders.get(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (!OrderStatus.PENDING_PAYMENT.equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确，当前状态：" + order.getStatus());
        }

        Product product = repository.products.get(order.getProductId());
        product.setLockedStock(product.getLockedStock() + order.getQuantity());
        product.setUpdateTime(LocalDateTime.now());

        order.setStatus(OrderStatus.PAID);
        order.setPayTime(LocalDateTime.now());
        order.setPickUpCode(generatePickUpCode());
        order.setUpdateTime(LocalDateTime.now());

        GroupBuyActivity activity = repository.activities.get(order.getActivityId());
        activity.setCurrentGroupSize(activity.getCurrentGroupSize() + 1);
        activity.setUpdateTime(LocalDateTime.now());

        boolean justFormed = false;
        if (activity.getCurrentGroupSize() >= activity.getMinGroupSize() && !"GROUP_FORMED".equals(activity.getStatus())) {
            activity.setStatus("GROUP_FORMED");
            justFormed = true;
            List<Order> activityOrders = repository.getOrdersByActivityId(activity.getId());
            for (Order o : activityOrders) {
                if (OrderStatus.PAID.equals(o.getStatus())) {
                    o.setStatus(OrderStatus.GROUP_FORMED);
                    o.setUpdateTime(LocalDateTime.now());
                }
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        result.put("activity", activity);
        result.put("justFormed", justFormed);
        result.put("currentGroupSize", activity.getCurrentGroupSize());
        result.put("minGroupSize", activity.getMinGroupSize());
        return result;
    }

    private String generatePickUpCode() {
        return String.valueOf((int) ((Math.random() * 9 + 1) * 100000));
    }

    public List<Order> getAllOrders() {
        return new ArrayList<>(repository.orders.values());
    }

    public Order getOrderById(String orderId) {
        return repository.orders.get(orderId);
    }

    public List<Order> getOrdersByUserId(String userId) {
        List<Order> result = new ArrayList<>();
        for (Order order : repository.orders.values()) {
            if (userId.equals(order.getUserId())) {
                result.add(order);
            }
        }
        return result;
    }
}