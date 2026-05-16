package com.groupbuy.service;

import com.groupbuy.entity.*;
import com.groupbuy.enums.OrderStatus;
import com.groupbuy.repository.DataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DeliveryService {

    @Autowired
    private DataRepository repository;

    public List<Order> getLeaderPendingDeliveryList(String leaderId) {
        List<Order> result = new ArrayList<>();
        for (Order order : repository.orders.values()) {
            if (leaderId.equals(order.getLeaderId()) &&
                    (OrderStatus.GROUP_FORMED.equals(order.getStatus()) ||
                            OrderStatus.WAITING_DELIVERY.equals(order.getStatus()))) {
                result.add(order);
            }
        }
        return result;
    }

    public List<DeliveryBatch> createDeliveryBatches() {
        List<DeliveryBatch> batches = new ArrayList<>();
        List<Order> groupFormedOrders = new ArrayList<>();

        for (Order order : repository.orders.values()) {
            if (OrderStatus.GROUP_FORMED.equals(order.getStatus())) {
                groupFormedOrders.add(order);
            }
        }

        Map<String, List<Order>> ordersByCommunityAndLeader = groupFormedOrders.stream()
                .collect(Collectors.groupingBy(o -> o.getCommunityId() + "_" + o.getLeaderId()));

        for (Map.Entry<String, List<Order>> entry : ordersByCommunityAndLeader.entrySet()) {
            List<Order> orders = entry.getValue();
            if (orders.isEmpty()) continue;

            Order firstOrder = orders.get(0);

            DeliveryBatch batch = new DeliveryBatch();
            batch.setId(UUID.randomUUID().toString());
            batch.setBatchNo("DB" + System.currentTimeMillis());
            batch.setCommunityId(firstOrder.getCommunityId());
            batch.setCommunityName(firstOrder.getCommunityName());
            batch.setLeaderId(firstOrder.getLeaderId());
            batch.setLeaderName(firstOrder.getLeaderName());
            batch.setOrderIds(orders.stream().map(Order::getId).collect(Collectors.toList()));
            batch.setOrderCount(orders.size());
            batch.setDeliveryTime(LocalDateTime.now());
            batch.setLeaderConfirmed(false);
            batch.setCreateTime(LocalDateTime.now());

            repository.deliveryBatches.put(batch.getId(), batch);

            for (Order order : orders) {
                order.setStatus(OrderStatus.WAITING_DELIVERY);
                order.setUpdateTime(LocalDateTime.now());
            }

            batches.add(batch);
        }

        return batches;
    }

    public DeliveryBatch leaderConfirmDelivery(String batchId) {
        DeliveryBatch batch = repository.deliveryBatches.get(batchId);
        if (batch == null) {
            throw new RuntimeException("配送批次不存在");
        }

        if (batch.getLeaderConfirmed()) {
            throw new RuntimeException("配送批次已确认");
        }

        batch.setLeaderConfirmed(true);
        batch.setLeaderConfirmTime(LocalDateTime.now());

        for (String orderId : batch.getOrderIds()) {
            Order order = repository.orders.get(orderId);
            if (order != null) {
                order.setStatus(OrderStatus.WAITING_PICKUP);
                order.setUpdateTime(LocalDateTime.now());
            }
        }

        return batch;
    }

    public List<DeliveryBatch> getAllDeliveryBatches() {
        return new ArrayList<>(repository.deliveryBatches.values());
    }
}