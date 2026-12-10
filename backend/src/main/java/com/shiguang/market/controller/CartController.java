package com.shiguang.market.controller;

import com.shiguang.market.common.ApiResponse;
import com.shiguang.market.dto.ShopDtos.*;
import com.shiguang.market.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService service;
    @GetMapping public ApiResponse<CartView> get(Authentication a) { return ApiResponse.ok(service.get(uid(a))); }
    @PostMapping public ApiResponse<CartView> add(Authentication a, @Valid @RequestBody CartRequest r) { return ApiResponse.ok(service.add(uid(a), r)); }
    @PutMapping("/{id}") public ApiResponse<CartView> update(Authentication a, @PathVariable Long id, @Valid @RequestBody QuantityRequest r) { return ApiResponse.ok(service.update(uid(a), id, r.quantity())); }
    @DeleteMapping("/{id}") public ApiResponse<CartView> delete(Authentication a, @PathVariable Long id) { return ApiResponse.ok(service.delete(uid(a), id)); }
    private Long uid(Authentication a) { return (Long) a.getPrincipal(); }
}
