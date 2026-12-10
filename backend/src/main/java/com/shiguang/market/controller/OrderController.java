package com.shiguang.market.controller;

import com.shiguang.market.common.ApiResponse;
import com.shiguang.market.dto.ShopDtos.*;
import com.shiguang.market.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 订单接口：创建、查询、支付与取消。
 * <p>AI 辅助生成：作者已阅读理解其逻辑，并对本类代码负责。</p>
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService service;
    @PostMapping public ApiResponse<OrderView> create(Authentication a, @Valid @RequestBody CreateOrderRequest r) { return ApiResponse.ok(service.create(uid(a), r)); }
    @GetMapping public ApiResponse<List<OrderView>> mine(Authentication a) { return ApiResponse.ok(service.mine(uid(a))); }
    @GetMapping("/{id}") public ApiResponse<OrderView> detail(Authentication a, @PathVariable Long id) { return ApiResponse.ok(service.detail(uid(a), id)); }
    @PostMapping("/{id}/pay") public ApiResponse<OrderView> pay(Authentication a, @PathVariable Long id) { return ApiResponse.ok(service.pay(uid(a), id)); }
    @PostMapping("/{id}/cancel") public ApiResponse<OrderView> cancel(Authentication a, @PathVariable Long id) { return ApiResponse.ok(service.cancel(uid(a), id)); }
    private Long uid(Authentication a) { return (Long) a.getPrincipal(); }
}

