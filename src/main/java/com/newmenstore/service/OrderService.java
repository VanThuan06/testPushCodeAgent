package com.newmenstore.service;

import com.newmenstore.dto.OrderItemRequest;
import com.newmenstore.dto.OrderItemResponse;
import com.newmenstore.dto.OrderRequest;
import com.newmenstore.dto.OrderResponse;
import com.newmenstore.entity.Order;
import com.newmenstore.entity.OrderItem;
import com.newmenstore.entity.Product;
import com.newmenstore.repository.OrderRepository;
import com.newmenstore.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @Transactional
    public OrderResponse createOrder(OrderRequest request, String idempotencyKeyHeader) {
        // Xác định idempotencyKey từ header hoặc từ request object
        String key = idempotencyKeyHeader != null ? idempotencyKeyHeader : request.getIdempotencyKey();

        if (key != null && !key.isBlank()) {
            var existingOrder = orderRepository.findByIdempotencyKey(key);
            if (existingOrder.isPresent()) {
                return mapToOrderResponse(existingOrder.get());
            }
        }

        String orderType = request.getOrderType() != null ? request.getOrderType() : "ONLINE";
        // REQ-002: Đặt hàng trực tuyến (ONLINE) có trạng thái PENDING
        // REQ-003: Bán hàng tại quầy (POS) có trạng thái COMPLETED
        String status = "POS".equalsIgnoreCase(orderType) ? "COMPLETED" : "PENDING";

        Order order = Order.builder()
                .customerName(request.getCustomerName())
                .idempotencyKey(key)
                .orderType(orderType)
                .status(status)
                .items(new ArrayList<>())
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemReq : request.getItems()) {
            // REQ-002: Sử dụng khóa bi quan (pessimistic locking) để ngăn chặn bán vượt tồn kho trong các request đồng thời
            Product product = productRepository.findByIdWithLock(itemReq.getProductId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + itemReq.getProductId()));

            if (product.getStockQuantity() < itemReq.getQuantity()) {
                throw new RuntimeException("Sản phẩm '" + product.getName() + "' không đủ tồn kho. Tồn kho hiện tại: " + product.getStockQuantity() + ", yêu cầu: " + itemReq.getQuantity());
            }

            // REQ-001/REQ-002: Tính toán số học chính xác bằng BigDecimal cho đơn giá, số lượng và phần trăm giảm giá
            BigDecimal unitPrice = product.getPrice();
            BigDecimal quantityDecimal = BigDecimal.valueOf(itemReq.getQuantity());
            BigDecimal discountPercent = itemReq.getDiscountPercent() != null 
                    ? itemReq.getDiscountPercent() 
                    : BigDecimal.ZERO;

            BigDecimal subtotal = unitPrice.multiply(quantityDecimal);
            BigDecimal discountAmount = subtotal.multiply(discountPercent)
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal lineTotal = subtotal.subtract(discountAmount)
                    .setScale(2, RoundingMode.HALF_UP);

            totalAmount = totalAmount.add(lineTotal);

            // Cập nhật số lượng tồn kho
            product.setStockQuantity(product.getStockQuantity() - itemReq.getQuantity());
            productRepository.save(product);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(itemReq.getQuantity())
                    .unitPrice(unitPrice)
                    .discountPercent(discountPercent)
                    .lineTotal(lineTotal)
                    .build();

            order.getItems().add(orderItem);
        }

        order.setTotalAmount(totalAmount.setScale(2, RoundingMode.HALF_UP));
        Order savedOrder = orderRepository.save(order);

        return mapToOrderResponse(savedOrder);
    }

    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với ID: " + id));
        return mapToOrderResponse(order);
    }

    private OrderResponse mapToOrderResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(item -> OrderItemResponse.builder()
                        .productId(item.getProduct().getId())
                        .productName(item.getProduct().getName())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .discountPercent(item.getDiscountPercent())
                        .lineTotal(item.getLineTotal())
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .customerName(order.getCustomerName())
                .totalAmount(order.getTotalAmount())
                .orderDate(order.getOrderDate())
                .status(order.getStatus())
                .idempotencyKey(order.getIdempotencyKey())
                .orderType(order.getOrderType())
                .items(itemResponses)
                .build();
    }
}
