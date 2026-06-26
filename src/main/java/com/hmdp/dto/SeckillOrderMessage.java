package com.hmdp.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class SeckillOrderMessage implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long voucherId;
    private Long userId;
    private Long orderId;
}