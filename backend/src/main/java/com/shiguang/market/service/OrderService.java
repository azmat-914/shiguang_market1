package com.shiguang.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.shiguang.market.common.BizException;
import com.shiguang.market.dto.ShopDtos.*;
import com.shiguang.market.entity.*;
import com.shiguang.market.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单业务：下单扣库存、支付、取消回滚库存、订单快照与状态流转。
 * <p>AI 辅助生成：作者已阅读理解其逻辑，并对本类代码负责。</p>
 */
@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderMapper orderMapper;
    private final OrderItemMapper itemMapper;
    private final CartItemMapper cartMapper;
    private final ProductMapper productMapper;
    private final MailService mailService;

    @Transactional
    public OrderView create(Long userId, CreateOrderRequest request) {
        List<CartItem> cart = cartMapper.selectList(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
        if (cart.isEmpty()) throw new BizException(400, "购物车为空");
        List<OrderItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem line : cart) {
            Product p = productMapper.selectById(line.getProductId());
            if (p == null || !Boolean.TRUE.equals(p.getActive())) throw new BizException(409, "购物车中有商品已下架");
            int changed = productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, p.getId()).eq(Product::getActive, true)
                .ge(Product::getStock, line.getQuantity())
                .setSql("stock = stock - " + line.getQuantity()));
            if (changed != 1) throw new BizException(409, p.getName() + " 库存不足");
            OrderItem item = new OrderItem();
            item.setProductId(p.getId()); item.setProductName(p.getName()); item.setImageUrl(p.getImageUrl());
            item.setUnitPrice(p.getPrice()); item.setQuantity(line.getQuantity());
            item.setSubtotal(p.getPrice().multiply(BigDecimal.valueOf(line.getQuantity())));
            items.add(item);
            total = total.add(item.getSubtotal());
        }
        Order order = new Order();
        order.setOrderNo("SG" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
            + ThreadLocalRandom.current().nextInt(100, 999));
        order.setUserId(userId); order.setReceiverName(request.receiverName()); order.setPhone(request.phone());
        order.setAddress(request.address()); order.setTotalAmount(total); order.setStatus("PENDING_PAYMENT");
        order.setCreatedAt(LocalDateTime.now());
        orderMapper.insert(order);
        items.forEach(item -> { item.setOrderId(order.getId()); itemMapper.insert(item); });
        cartMapper.delete(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
        return view(order);
    }

    @Transactional
    public OrderView pay(Long userId, Long id) {
        Order order = own(userId, id);
        if (!"PENDING_PAYMENT".equals(order.getStatus())) throw new BizException(409, "当前订单状态不可支付");
        order.setStatus("PAID");
        order.setPaidAt(LocalDateTime.now());
        orderMapper.updateById(order);
        mailService.orderPaid(order, view(order));
        return view(order);
    }

    @Transactional
    public OrderView cancel(Long userId, Long id) {
        Order order = own(userId, id);
        if (!"PENDING_PAYMENT".equals(order.getStatus())) throw new BizException(409, "当前订单状态不可取消");
        List<OrderItem> items = itemMapper.selectList(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, id));
        for (OrderItem item : items) {
            Product p = productMapper.selectById(item.getProductId());
            if (p != null) {
                productMapper.update(null, new LambdaUpdateWrapper<Product>()
                    .eq(Product::getId, p.getId())
                    .setSql("stock = stock + " + item.getQuantity()));
            }
        }
        order.setStatus("CANCELLED");
        orderMapper.updateById(order);
        return view(order);
    }

    public List<OrderView> mine(Long userId) {
        return orderMapper.selectList(new LambdaQueryWrapper<Order>()
            .eq(Order::getUserId, userId).orderByDesc(Order::getCreatedAt)).stream().map(this::view).toList();
    }

    public OrderView detail(Long userId, Long id) { return view(own(userId, id)); }

    public OrderView view(Order order) {
        List<OrderLine> lines = itemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
            .eq(OrderItem::getOrderId, order.getId())).stream()
            .map(i -> new OrderLine(i.getProductId(), i.getProductName(), i.getImageUrl(), i.getUnitPrice(), i.getQuantity(), i.getSubtotal()))
            .toList();
        return new OrderView(order.getId(), order.getOrderNo(), order.getReceiverName(), order.getPhone(),
            order.getAddress(), order.getTotalAmount(), order.getStatus(), order.getPaidAt(), order.getCreatedAt(), lines);
    }

    private Order own(Long userId, Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null || !Objects.equals(order.getUserId(), userId)) throw new BizException(404, "订单不存在");
        return order;
    }
}

