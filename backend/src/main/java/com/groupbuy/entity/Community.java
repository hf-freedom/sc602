package com.groupbuy.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Community {
    private String id;
    private String name;
    private String address;
    private String city;
    private LocalDateTime createTime;
}