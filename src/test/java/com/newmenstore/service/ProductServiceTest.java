package com.newmenstore.service;

import com.newmenstore.dto.ProductRequest;
import com.newmenstore.dto.ProductResponse;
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
class ProductServiceTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
    }

    @Test
    void testCreateProductSuccess() {
        ProductRequest request = ProductRequest.builder()
                .name("Chuột gaming NEWMEN")
                .category("Chuột gaming")
                .price(new BigDecimal("450000.00"))
                .stockQuantity(50)
                .build();

        ProductResponse response = productService.createProduct(request);

        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals("Chuột gaming NEWMEN", response.getName());
        assertEquals("Chuột gaming", response.getCategory());
        assertEquals(0, new BigDecimal("450000.00").compareTo(response.getPrice()));
        assertEquals(50, response.getStockQuantity());

        // Kiểm tra lấy danh sách sản phẩm
        List<ProductResponse> products = productService.getAllProducts();
        assertEquals(1, products.size());
    }

    @Test
    void testGetProductByIdNotFound() {
        Exception exception = assertThrows(RuntimeException.class, () -> {
            productService.getProductById(999L);
        });

        assertTrue(exception.getMessage().contains("Không tìm thấy sản phẩm"));
    }
}
