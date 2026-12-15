package com.newmenstore.service;

import com.newmenstore.dto.OrderItemRequest;
import com.newmenstore.dto.OrderRequest;
import com.newmenstore.dto.OrderResponse;
import com.newmenstore.entity.Product;
import com.newmenstore.repository.OrderRepository;
import com.newmenstore.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class OrderServiceTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    private Product testProduct;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        productRepository.deleteAll();

        testProduct = Product.builder()
                .name("Bàn phím cơ NEWMEN")
                .category("Bàn phím cơ")
                .price(new BigDecimal("1250000.50"))
                .stockQuantity(10)
                .build();
        testProduct = productRepository.save(testProduct);
    }

    @Test
    void testCreateOrderWithBigDecimalCalculationAndDiscount() {
        // REQ-001: Kiểm thử tính toán chính xác bằng BigDecimal với đơn giá (1250000.50), số lượng (2) và chiết khấu (10%)
        // Tạm tính = 1250000.50 * 2 = 2500001.00
        // Chiết khấu = 2500001.00 * 10 / 100 = 250000.10
        // Tổng dòng = 2500001.00 - 250000.10 = 2250000.90

        OrderItemRequest itemReq = OrderItemRequest.builder()
                .productId(testProduct.getId())
                .quantity(2)
                .discountPercent(new BigDecimal("10.00"))
                .build();

        OrderRequest orderReq = OrderRequest.builder()
                .customerName("Nguyễn Văn A")
                .items(List.of(itemReq))
                .build();

        OrderResponse response = orderService.createOrder(orderReq);

        assertNotNull(response);
        assertEquals("Nguyễn Văn A", response.getCustomerName());
        assertEquals(0, new BigDecimal("2250000.90").compareTo(response.getTotalAmount()));

        // Kiểm tra tồn kho được cập nhật chính xác (10 - 2 = 8)
        Product updatedProduct = productRepository.findById(testProduct.getId()).orElseThrow();
        assertEquals(8, updatedProduct.getStockQuantity());
    }

    @Test
    void testCreateOrderInsufficientStockThrowsException() {
        // REQ-002: Kiểm thử đặt hàng vượt quá tồn kho phải ném ra ngoại lệ
        OrderItemRequest itemReq = OrderItemRequest.builder()
                .productId(testProduct.getId())
                .quantity(15) // tồn kho chỉ có 10
                .discountPercent(BigDecimal.ZERO)
                .build();

        OrderRequest orderReq = OrderRequest.builder()
                .customerName("Trần Thị B")
                .items(List.of(itemReq))
                .build();

        Exception exception = assertThrows(RuntimeException.class, () -> {
            orderService.createOrder(orderReq);
        });

        assertTrue(exception.getMessage().contains("không đủ tồn kho"));

        // Kiểm tra tồn kho không đổi
        Product updatedProduct = productRepository.findById(testProduct.getId()).orElseThrow();
        assertEquals(10, updatedProduct.getStockQuantity());
    }
}
