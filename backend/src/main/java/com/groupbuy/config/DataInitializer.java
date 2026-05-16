package com.groupbuy.config;

import com.groupbuy.entity.*;
import com.groupbuy.enums.ActivityStatus;
import com.groupbuy.repository.DataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private DataRepository repository;

    @Override
    public void run(String... args) throws Exception {
        initCommunities();
        initLeaders();
        initUsers();
        initProducts();
        initActivities();
    }

    private void initCommunities() {
        Community c1 = new Community();
        c1.setId(UUID.randomUUID().toString());
        c1.setName("阳光花园");
        c1.setAddress("北京市朝阳区阳光花园");
        c1.setCity("北京");
        c1.setCreateTime(LocalDateTime.now());
        repository.communities.put(c1.getId(), c1);

        Community c2 = new Community();
        c2.setId(UUID.randomUUID().toString());
        c2.setName("幸福小区");
        c2.setAddress("北京市海淀区幸福小区");
        c2.setCity("北京");
        c2.setCreateTime(LocalDateTime.now());
        repository.communities.put(c2.getId(), c2);
    }

    private void initLeaders() {
        Community firstCommunity = repository.communities.values().iterator().next();

        Leader l1 = new Leader();
        l1.setId(UUID.randomUUID().toString());
        l1.setName("张团长");
        l1.setPhone("13800138001");
        l1.setCommunityId(firstCommunity.getId());
        l1.setPickUpAddress("阳光花园东门便利店");
        l1.setCreateTime(LocalDateTime.now());
        repository.leaders.put(l1.getId(), l1);

        Leader l2 = new Leader();
        l2.setId(UUID.randomUUID().toString());
        l2.setName("李团长");
        l2.setPhone("13800138002");
        l2.setCommunityId(firstCommunity.getId());
        l2.setPickUpAddress("阳光花园西门超市");
        l2.setCreateTime(LocalDateTime.now());
        repository.leaders.put(l2.getId(), l2);
    }

    private void initUsers() {
        Community firstCommunity = repository.communities.values().iterator().next();

        User u1 = new User();
        u1.setId(UUID.randomUUID().toString());
        u1.setName("王用户");
        u1.setPhone("13900139001");
        u1.setCommunityId(firstCommunity.getId());
        u1.setAddress("阳光花园1号楼101");
        u1.setCreateTime(LocalDateTime.now());
        repository.users.put(u1.getId(), u1);

        User u2 = new User();
        u2.setId(UUID.randomUUID().toString());
        u2.setName("赵用户");
        u2.setPhone("13900139002");
        u2.setCommunityId(firstCommunity.getId());
        u2.setAddress("阳光花园2号楼202");
        u2.setCreateTime(LocalDateTime.now());
        repository.users.put(u2.getId(), u2);
    }

    private void initProducts() {
        Product p1 = new Product();
        p1.setId(UUID.randomUUID().toString());
        p1.setName("新鲜草莓");
        p1.setDescription("当季新鲜草莓，香甜可口");
        p1.setPrice(new BigDecimal("39.90"));
        p1.setGroupBuyPrice(new BigDecimal("29.90"));
        p1.setStock(100);
        p1.setLockedStock(0);
        p1.setCreateTime(LocalDateTime.now());
        p1.setUpdateTime(LocalDateTime.now());
        repository.products.put(p1.getId(), p1);

        Product p2 = new Product();
        p2.setId(UUID.randomUUID().toString());
        p2.setName("有机蔬菜");
        p2.setDescription("绿色有机蔬菜组合");
        p2.setPrice(new BigDecimal("59.90"));
        p2.setGroupBuyPrice(new BigDecimal("39.90"));
        p2.setStock(200);
        p2.setLockedStock(0);
        p2.setCreateTime(LocalDateTime.now());
        p2.setUpdateTime(LocalDateTime.now());
        repository.products.put(p2.getId(), p2);
    }

    private void initActivities() {
        Product firstProduct = repository.products.values().iterator().next();

        GroupBuyActivity a1 = new GroupBuyActivity();
        a1.setId(UUID.randomUUID().toString());
        a1.setProductId(firstProduct.getId());
        a1.setProductName(firstProduct.getName());
        a1.setGroupBuyPrice(firstProduct.getGroupBuyPrice());
        a1.setMinGroupSize(5);
        a1.setCurrentGroupSize(0);
        a1.setStartTime(LocalDateTime.now().minusDays(1));
        a1.setEndTime(LocalDateTime.now().plusDays(2));
        a1.setStatus("ONGOING");
        a1.setCreateTime(LocalDateTime.now());
        a1.setUpdateTime(LocalDateTime.now());
        repository.activities.put(a1.getId(), a1);
    }
}