package com.newmenstore.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRequest {

    @NotBlank(message = "Tên khách hàng không được để trống")
    private String customerName;

    @NotEmpty(message = "Danh sách sản phẩm trong đơn hàng không được để trống")
    @Valid
    private List<OrderItemRequest> items;

    private String idempotencyKey; // Chống tạo trùng đơn khi checkout
    private String orderType; // ONLINE hoặc POS
}
