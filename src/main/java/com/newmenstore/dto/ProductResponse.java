package com.newmenstore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {
    private Long id;
    private String name;
    private String sku;
    private String barcode;
    private String category; // Loại sản phẩm
    private String attributes;
    private String imageUrl;
    private BigDecimal price;
    private Integer stockQuantity;
}
