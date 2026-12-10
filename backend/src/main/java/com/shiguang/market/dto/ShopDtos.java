package com.shiguang.market.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class ShopDtos {
    private ShopDtos() {}
    public record CartRequest(@NotNull Long productId, @NotNull @Min(1) Integer quantity) {}
    public record QuantityRequest(@NotNull @Min(1) Integer quantity) {}
    public record CartLine(Long id, Long productId, String name, String imageUrl, BigDecimal price,
                           Integer stock, Integer quantity, BigDecimal subtotal, Boolean available) {}
    public record CartView(List<CartLine> items, Integer totalQuantity, BigDecimal totalAmount) {}
    public record CreateOrderRequest(
        @NotBlank @Size(max=30) String receiverName,
        @Pattern(regexp="^1\\d{10}$", message="手机号格式不正确") String phone,
        @NotBlank @Size(max=200) String address
    ) {}
    public record OrderLine(Long productId, String productName, String imageUrl, BigDecimal unitPrice,
                            Integer quantity, BigDecimal subtotal) {}
    public record OrderView(Long id, String orderNo, String receiverName, String phone, String address,
                            BigDecimal totalAmount, String status, LocalDateTime paidAt,
                            LocalDateTime createdAt, List<OrderLine> items) {}
    public record StatusRequest(@NotBlank String status) {}
}

