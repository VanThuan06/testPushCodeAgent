package com.newmenstore.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên sản phẩm không được để trống")
    @Column(nullable = false)
    private String name;

    @Column(unique = true)
    private String sku; // Mã SKU sản phẩm

    @Column(unique = true)
    private String barcode; // Mã vạch sản phẩm cho POS

    @NotBlank(message = "Loại sản phẩm không được để trống")
    @Column(nullable = false)
    private String category; // Loại sản phẩm (ví dụ: Bàn phím, Chuột, Tai nghe)

    @Column
    private String attributes; // Thuộc tính chi tiết (Màu sắc, Switch, Kết nối...)

    @Column
    private String imageUrl; // URL ảnh sản phẩm / tải ảnh

    @NotNull(message = "Đơn giá không được để trống")
    @DecimalMin(value = "0.0", inclusive = false, message = "Đơn giá phải lớn hơn 0")
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal price;

    @NotNull(message = "Số lượng tồn kho không được để trống")
    @Min(value = 0, message = "Số lượng tồn kho không được âm")
    @Column(nullable = false)
    private Integer stockQuantity;
}
