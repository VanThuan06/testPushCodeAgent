package com.newmenstore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {
    private Long id;
    private String customerName;
    private BigDecimal totalAmount;
    private LocalDateTime orderDate;
    private String status;
    private String idempotencyKey;
    private String orderType;
    private List<OrderItemResponse> items;
}
