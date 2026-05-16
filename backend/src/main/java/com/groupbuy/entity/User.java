package com.groupbuy.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class User {
    private String id;
    private String name;
    private String phone;
    private String communityId;
    private String address;
    private LocalDateTime createTime;
}