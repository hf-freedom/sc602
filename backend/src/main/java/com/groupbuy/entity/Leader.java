package com.groupbuy.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Leader {
    private String id;
    private String name;
    private String phone;
    private String communityId;
    private String pickUpAddress;
    private LocalDateTime createTime;
}