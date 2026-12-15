package com.newmenstore.service;

import com.newmenstore.dto.ProductRequest;
import com.newmenstore.dto.ProductResponse;
import com.newmenstore.entity.Product;
import com.newmenstore.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;\nimport org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {\n\n    private final ProductRepository productRepository;\n\n    @Transactional\n    public ProductResponse createProduct(ProductRequest request) {\n        Product product = Product.builder()\n                .name(request.getName())\n                .sku(request.getSku())\n                .barcode(request.getBarcode())\n                .category(request.getCategory())\n                .attributes(request.getAttributes())\n                .imageUrl(request.getImageUrl())\n                .price(request.getPrice())\n                .stockQuantity(request.getStockQuantity())\n                .build();\n\n        Product savedProduct = productRepository.save(product);\n        return mapToProductResponse(savedProduct);\n    }\n\n    public List<ProductResponse> getAllProducts() {\n        return productRepository.findAll().stream()\n                .map(this::mapToProductResponse)\n                .collect(Collectors.toList());\n    }\n\n    public ProductResponse getProductById(Long id) {\n        Product product = productRepository.findById(id)\n                .orElseThrow(() -> new RuntimeException(\"Không tìm thấy sản phẩm với ID: \" + id));\n        return mapToProductResponse(product);\n    }\n\n    private ProductResponse mapToProductResponse(Product product) {\n        return ProductResponse.builder()\n                .id(product.getId())\n                .name(product.getName())\n                .sku(product.getSku())\n                .barcode(product.getBarcode())\n                .category(product.getCategory())\n                .attributes(product.getAttributes())\n                .imageUrl(product.getImageUrl())\n                .price(product.getPrice())\n                .stockQuantity(product.getStockQuantity())\n                .build();\n    }\n}\n