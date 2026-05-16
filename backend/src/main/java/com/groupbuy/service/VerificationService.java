package com.groupbuy.service;

import com.groupbuy.entity.ExceptionOrder;
import com.groupbuy.entity.Order;
import com.groupbuy.enums.OrderStatus;
import com.groupbuy.repository.DataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class VerificationService {

    @Autowired
    private DataRepository repository;

    public Order verifyOrder(String pickUpCode, String operator) {
        Order order = null;
        for (Order o : repository.orders.values()) {
            if (pickUpCode.equals(o.getPickUpCode())) {
                order = o;
                break;
            }
        }

        if (order == null) {
            ExceptionOrder exOrder = new ExceptionOrder();
            exOrder.setId(UUID.randomUUID().toString());
            exOrder.setOrderId("unknown");
            exOrder.setOrderNo("unknown");
            exOrder.setReason("提货码不存在: " + pickUpCode);
            exOrder.setProcessed(false);
            exOrder.setProcessor(operator);
            exOrder.setCreateTime(LocalDateTime.now());
            repository.exceptionOrders.put(exOrder.getId(), exOrder);
            throw new RuntimeException("提货码不存在，已进入异常处理");
        }

        if (!OrderStatus.WAITING_PICKUP.equals(order.getStatus())) {
            ExceptionOrder exOrder = new ExceptionOrder();
            exOrder.setId(UUID.randomUUID().toString());
            exOrder.setOrderId(order.getId());
            exOrder.setOrderNo(order.getOrderNo());
            exOrder.setReason("订单状态不正确，当前状态: " + order.getStatus().getDesc());
            exOrder.setProcessed(false);
            exOrder.setProcessor(operator);
            exOrder.setCreateTime(LocalDateTime.now());
            repository.exceptionOrders.put(exOrder.getId(), exOrder);
            throw new RuntimeException("订单状态不正确，已进入异常处理");
        }

        if (order.getVerified()) {
            ExceptionOrder exOrder = new ExceptionOrder();
            exOrder.setId(UUID.randomUUID().toString());
            exOrder.setOrderId(order.getId());
            exOrder.setOrderNo(order.getOrderNo());
            exOrder.setReason("订单已核销，不能重复核销");
            exOrder.setProcessed(false);
            exOrder.setProcessor(operator);
            exOrder.setCreateTime(LocalDateTime.now());
            repository.exceptionOrders.put(exOrder.getId(), exOrder);
            throw new RuntimeException("订单已核销，已进入异常处理");
        }

        order.setStatus(OrderStatus.VERIFIED);
        order.setVerified(true);
        order.setVerifyTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());

        return order;
    }

    public List<ExceptionOrder> getAllExceptionOrders() {
        return new ArrayList<>(repository.exceptionOrders.values());
    }

    public ExceptionOrder processExceptionOrder(String exceptionId, String processor) {
        ExceptionOrder exOrder = repository.exceptionOrders.get(exceptionId);
        if (exOrder == null) {
            throw new RuntimeException("异常订单不存在");
        }

        exOrder.setProcessed(true);
        exOrder.setProcessor(processor);
        exOrder.setProcessTime(LocalDateTime.now());

        return exOrder;
    }
}