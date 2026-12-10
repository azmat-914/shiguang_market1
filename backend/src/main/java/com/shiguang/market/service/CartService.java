package com.shiguang.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shiguang.market.common.BizException;
import com.shiguang.market.dto.ShopDtos.*;
import com.shiguang.market.entity.*;
import com.shiguang.market.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.*;

/**
 * 购物车业务：查询、加购、改数量与删除。
 * <p>AI 辅助生成：作者已阅读理解其逻辑，并对本类代码负责。</p>
 */
@Service
@RequiredArgsConstructor
public class CartService {
    private final CartItemMapper cartMapper;
    private final ProductMapper productMapper;

    public CartView get(Long userId) {
        List<CartItem> rows = cartMapper.selectList(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
        List<CartLine> lines = rows.stream().map(row -> {
            Product p = productMapper.selectById(row.getProductId());
            boolean available = p != null && Boolean.TRUE.equals(p.getActive()) && p.getStock() >= row.getQuantity();
            BigDecimal price = p == null ? BigDecimal.ZERO : p.getPrice();
            return new CartLine(row.getId(), row.getProductId(), p == null ? "商品已删除" : p.getName(),
                p == null ? "" : p.getImageUrl(), price, p == null ? 0 : p.getStock(), row.getQuantity(),
                price.multiply(BigDecimal.valueOf(row.getQuantity())), available);
        }).toList();
        int quantity = lines.stream().mapToInt(CartLine::quantity).sum();
        BigDecimal amount = lines.stream().map(CartLine::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartView(lines, quantity, amount);
    }

    public CartView add(Long userId, CartRequest request) {
        Product p = productMapper.selectById(request.productId());
        if (p == null || !Boolean.TRUE.equals(p.getActive())) throw new BizException(400, "商品已下架");
        CartItem item = cartMapper.selectOne(new LambdaQueryWrapper<CartItem>()
            .eq(CartItem::getUserId, userId).eq(CartItem::getProductId, request.productId()));
        int target = request.quantity() + (item == null ? 0 : item.getQuantity());
        if (target > p.getStock()) throw new BizException(409, "购买数量超过库存");
        if (item == null) {
            item = new CartItem();
            item.setUserId(userId); item.setProductId(p.getId()); item.setQuantity(request.quantity());
            cartMapper.insert(item);
        } else {
            item.setQuantity(target); cartMapper.updateById(item);
        }
        return get(userId);
    }

    public CartView update(Long userId, Long id, int quantity) {
        CartItem item = own(userId, id);
        Product p = productMapper.selectById(item.getProductId());
        if (p == null || !Boolean.TRUE.equals(p.getActive()) || quantity > p.getStock())
            throw new BizException(409, "商品库存不足或已下架");
        item.setQuantity(quantity);
        cartMapper.updateById(item);
        return get(userId);
    }

    public CartView delete(Long userId, Long id) {
        cartMapper.deleteById(own(userId, id));
        return get(userId);
    }

    private CartItem own(Long userId, Long id) {
        CartItem item = cartMapper.selectById(id);
        if (item == null || !Objects.equals(item.getUserId(), userId)) throw new BizException(404, "购物车商品不存在");
        return item;
    }
}

