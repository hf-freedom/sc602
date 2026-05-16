package com.groupbuy.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ExceptionOrder {
    private String id;
    private String orderId;
    private String orderNo;
    private String reason;
    private Boolean processed;
    private String processor;
    private LocalDateTime processTime;
    private LocalDateTime createTime;
}