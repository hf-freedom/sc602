package com.groupbuy.controller;

import com.groupbuy.common.Result;
import com.groupbuy.entity.*;
import com.groupbuy.repository.DataRepository;
import com.groupbuy.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/common")
@CrossOrigin(origins = "*")
public class CommonController {

    @Autowired
    private DataRepository repository;

    @Autowired
    private DeliveryService deliveryService;

    @Autowired
    private VerificationService verificationService;

    @Autowired
    private ScheduledTaskService scheduledTaskService;

    @GetMapping("/users")
    public Result<List<User>> getUsers() {
        return Result.success(new ArrayList<>(repository.users.values()));
    }

    @PostMapping("/users")
    public Result<User> addUser(@RequestBody Map<String, String> params) {
        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setName(params.get("name"));
        user.setPhone(params.get("phone"));
        user.setCommunityId(params.get("communityId"));
        user.setAddress(params.get("address"));
        user.setCreateTime(LocalDateTime.now());
        repository.users.put(user.getId(), user);
        return Result.success(user);
    }

    @GetMapping("/leaders")
    public Result<List<Leader>> getLeaders() {
        return Result.success(new ArrayList<>(repository.leaders.values()));
    }

    @PostMapping("/leaders")
    public Result<Leader> addLeader(@RequestBody Map<String, String> params) {
        Leader leader = new Leader();
        leader.setId(UUID.randomUUID().toString());
        leader.setName(params.get("name"));
        leader.setPhone(params.get("phone"));
        leader.setCommunityId(params.get("communityId"));
        leader.setPickUpAddress(params.get("pickUpAddress"));
        leader.setCreateTime(LocalDateTime.now());
        repository.leaders.put(leader.getId(), leader);
        return Result.success(leader);
    }

    @GetMapping("/communities")
    public Result<List<Community>> getCommunities() {
        return Result.success(new ArrayList<>(repository.communities.values()));
    }

    @PostMapping("/communities")
    public Result<Community> addCommunity(@RequestBody Map<String, String> params) {
        Community community = new Community();
        community.setId(UUID.randomUUID().toString());
        community.setName(params.get("name"));
        community.setAddress(params.get("address"));
        community.setCity(params.get("city"));
        community.setCreateTime(LocalDateTime.now());
        repository.communities.put(community.getId(), community);
        return Result.success(community);
    }

    @GetMapping("/products")
    public Result<List<Product>> getProducts() {
        return Result.success(new ArrayList<>(repository.products.values()));
    }

    @PostMapping("/products")
    public Result<Product> addProduct(@RequestBody Map<String, Object> params) {
        Product product = new Product();
        product.setId(UUID.randomUUID().toString());
        product.setName((String) params.get("name"));
        product.setPrice(new BigDecimal(params.get("price").toString()));
        product.setGroupBuyPrice(new BigDecimal(params.get("groupBuyPrice").toString()));
        product.setStock(Integer.valueOf(params.get("stock").toString()));
        product.setLockedStock(0);
        product.setDescription((String) params.get("description"));
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        repository.products.put(product.getId(), product);
        return Result.success(product);
    }

    @GetMapping("/activities")
    public Result<List<GroupBuyActivity>> getActivities() {
        return Result.success(new ArrayList<>(repository.activities.values()));
    }

    @PostMapping("/activities")
    public Result<GroupBuyActivity> addActivity(@RequestBody Map<String, Object> params) {
        GroupBuyActivity activity = new GroupBuyActivity();
        String productId = (String) params.get("productId");
        Product product = repository.products.get(productId);
        if (product == null) {
            return Result.error("商品不存在");
        }
        activity.setId(UUID.randomUUID().toString());
        activity.setProductId(productId);
        activity.setProductName(product.getName());
        activity.setGroupBuyPrice(product.getGroupBuyPrice());
        activity.setMinGroupSize(Integer.valueOf(params.get("minGroupSize").toString()));
        activity.setCurrentGroupSize(0);
        activity.setStartTime(LocalDateTime.parse(params.get("startDate").toString() + "T00:00:00"));
        activity.setEndTime(LocalDateTime.parse(params.get("endDate").toString() + "T23:59:59"));
        activity.setStatus("ONGOING");
        activity.setCreateTime(LocalDateTime.now());
        activity.setUpdateTime(LocalDateTime.now());
        repository.activities.put(activity.getId(), activity);
        return Result.success(activity);
    }

    @GetMapping("/delivery-batches")
    public Result<List<DeliveryBatch>> getDeliveryBatches() {
        return Result.success(deliveryService.getAllDeliveryBatches());
    }

    @GetMapping("/leader/{leaderId}/pending-delivery")
    public Result<List<Order>> getLeaderPendingDelivery(@PathVariable String leaderId) {
        return Result.success(deliveryService.getLeaderPendingDeliveryList(leaderId));
    }

    @PostMapping("/delivery-batches/create")
    public Result<List<DeliveryBatch>> createDeliveryBatches() {
        return Result.success(deliveryService.createDeliveryBatches());
    }

    @PostMapping("/delivery-batches/{batchId}/confirm")
    public Result<DeliveryBatch> confirmDelivery(@PathVariable String batchId) {
        try {
            return Result.success(deliveryService.leaderConfirmDelivery(batchId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/verify")
    public Result<Order> verifyOrder(@RequestBody Map<String, String> params) {
        try {
            String pickUpCode = params.get("pickUpCode");
            String operator = params.getOrDefault("operator", "system");
            return Result.success(verificationService.verifyOrder(pickUpCode, operator));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/exception-orders")
    public Result<List<ExceptionOrder>> getExceptionOrders() {
        return Result.success(verificationService.getAllExceptionOrders());
    }

    @PostMapping("/exception-orders/{exceptionId}/process")
    public Result<ExceptionOrder> processExceptionOrder(@PathVariable String exceptionId, @RequestBody Map<String, String> params) {
        try {
            String processor = params.getOrDefault("processor", "admin");
            return Result.success(verificationService.processExceptionOrder(exceptionId, processor));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/statistics")
    public Result<List<DailyStatistics>> getStatistics() {
        return Result.success(scheduledTaskService.getAllStatistics());
    }

    @PostMapping("/trigger-refund-task")
    public Result<Map<String, Object>> triggerRefundTask() {
        Map<String, Object> result = scheduledTaskService.triggerRefundTask();
        return Result.success(result);
    }

    @PostMapping("/trigger-statistics-task")
    public Result<Void> triggerStatisticsTask() {
        scheduledTaskService.triggerStatisticsTask();
        return Result.success();
    }
}