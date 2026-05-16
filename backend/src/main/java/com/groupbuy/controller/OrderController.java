package com.groupbuy.controller;

import com.groupbuy.common.Result;
import com.groupbuy.entity.Order;
import com.groupbuy.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/create")
    public Result<Order> createOrder(@RequestBody Map<String, Object> params) {
        try {
            String userId = (String) params.get("userId");
            String activityId = (String) params.get("activityId");
            String leaderId = (String) params.get("leaderId");
            Integer quantity = (Integer) params.get("quantity");
            Order order = orderService.createOrder(userId, activityId, leaderId, quantity);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/pay/{orderId}")
    public Result<Map<String, Object>> payOrder(@PathVariable String orderId) {
        try {
            Map<String, Object> result = orderService.payOrder(orderId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping
    public Result<List<Order>> getAllOrders() {
        return Result.success(orderService.getAllOrders());
    }

    @GetMapping("/{orderId}")
    public Result<Order> getOrderById(@PathVariable String orderId) {
        Order order = orderService.getOrderById(orderId);
        if (order == null) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }

    @GetMapping("/user/{userId}")
    public Result<List<Order>> getOrdersByUserId(@PathVariable String userId) {
        return Result.success(orderService.getOrdersByUserId(userId));
    }
}