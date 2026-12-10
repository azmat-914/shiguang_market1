package com.shiguang.market.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shiguang.market.common.*;
import com.shiguang.market.dto.ShopDtos.*;
import com.shiguang.market.entity.*;
import com.shiguang.market.mapper.*;
import com.shiguang.market.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;
    private final OrderService orderService;
    private final JdbcTemplate jdbc;

    @GetMapping("/products")
    public ApiResponse<List<Product>> products() {
        return ApiResponse.ok(productMapper.selectList(new LambdaQueryWrapper<Product>().orderByDesc(Product::getCreatedAt)));
    }
    @PostMapping("/products")
    public ApiResponse<Product> create(@Valid @RequestBody Product p) {
        p.setId(null); p.setCreatedAt(LocalDateTime.now()); p.setUpdatedAt(LocalDateTime.now());
        if (p.getActive() == null) p.setActive(true);
        productMapper.insert(p); return ApiResponse.ok(p);
    }
    @PutMapping("/products/{id}")
    public ApiResponse<Product> update(@PathVariable Long id, @Valid @RequestBody Product p) {
        if (productMapper.selectById(id) == null) throw new BizException(404, "商品不存在");
        p.setId(id); p.setUpdatedAt(LocalDateTime.now()); productMapper.updateById(p); return ApiResponse.ok(productMapper.selectById(id));
    }
    @DeleteMapping("/products/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        Product p = productMapper.selectById(id);
        if (p == null) throw new BizException(404, "商品不存在");
        p.setActive(false); p.setUpdatedAt(LocalDateTime.now()); productMapper.updateById(p);
        return ApiResponse.ok();
    }

    @GetMapping("/orders")
    public ApiResponse<Page<Order>> orders(@RequestParam(defaultValue="1") long page,
        @RequestParam(defaultValue="20") long size, @RequestParam(required=false) String status,
        @RequestParam(required=false) String keyword) {
        var q = new LambdaQueryWrapper<Order>();
        if (status != null && !status.isBlank()) q.eq(Order::getStatus, status);
        if (keyword != null && !keyword.isBlank()) q.and(x -> x.like(Order::getOrderNo, keyword).or().like(Order::getReceiverName, keyword));
        q.orderByDesc(Order::getCreatedAt);
        return ApiResponse.ok(orderMapper.selectPage(new Page<>(page, Math.min(size, 100)), q));
    }
    @GetMapping("/orders/{id}")
    public ApiResponse<OrderView> order(@PathVariable Long id) {
        Order o = orderMapper.selectById(id);
        if (o == null) throw new BizException(404, "订单不存在");
        return ApiResponse.ok(orderService.view(o));
    }
    @PutMapping("/orders/{id}/status")
    public ApiResponse<OrderView> status(@PathVariable Long id, @Valid @RequestBody StatusRequest r) {
        Order o = orderMapper.selectById(id);
        if (o == null) throw new BizException(404, "订单不存在");
        Map<String, Set<String>> transitions = Map.of(
            "PENDING_PAYMENT", Set.of("CANCELLED"),
            "PAID", Set.of("SHIPPED", "CANCELLED"),
            "SHIPPED", Set.of("COMPLETED"),
            "COMPLETED", Set.of(),
            "CANCELLED", Set.of()
        );
        if (!transitions.getOrDefault(o.getStatus(), Set.of()).contains(r.status()))
            throw new BizException(409, "不允许从当前状态流转到目标状态");
        o.setStatus(r.status()); orderMapper.updateById(o); return ApiResponse.ok(orderService.view(o));
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String,Object>> stats(@RequestParam(defaultValue="30") int days) {
        int safeDays = Math.max(1, Math.min(days, 365));
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("summary", jdbc.queryForMap("""
            SELECT COUNT(*) orderCount, COALESCE(SUM(total_amount),0) revenue,
            COALESCE((SELECT SUM(quantity) FROM order_item oi JOIN orders o2 ON oi.order_id=o2.id
              WHERE o2.status IN ('PAID','SHIPPED','COMPLETED')),0) units
            FROM orders WHERE status IN ('PAID','SHIPPED','COMPLETED')
            """));
        result.put("trend", jdbc.queryForList("""
            SELECT DATE(created_at) date, COUNT(*) orderCount, SUM(total_amount) revenue
            FROM orders WHERE status IN ('PAID','SHIPPED','COMPLETED')
              AND created_at >= DATE_SUB(CURDATE(), INTERVAL ? DAY)
            GROUP BY DATE(created_at) ORDER BY date
            """, safeDays));
        result.put("topProducts", jdbc.queryForList("""
            SELECT product_name name, SUM(quantity) units, SUM(subtotal) revenue
            FROM order_item oi JOIN orders o ON oi.order_id=o.id
            WHERE o.status IN ('PAID','SHIPPED','COMPLETED')
            GROUP BY product_name ORDER BY revenue DESC LIMIT 10
            """));
        return ApiResponse.ok(result);
    }
}
