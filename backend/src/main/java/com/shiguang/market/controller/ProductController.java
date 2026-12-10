package com.shiguang.market.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shiguang.market.common.*;
import com.shiguang.market.entity.*;
import com.shiguang.market.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class ProductController {
    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;

    @GetMapping("/categories")
    public ApiResponse<List<Category>> categories() {
        return ApiResponse.ok(categoryMapper.selectList(
            new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder)));
    }

    @GetMapping("/products")
    public ApiResponse<Page<Product>> products(
        @RequestParam(defaultValue="1") long page,
        @RequestParam(defaultValue="12") long size,
        @RequestParam(required=false) String keyword,
        @RequestParam(required=false) Long categoryId,
        @RequestParam(required=false) BigDecimal minPrice,
        @RequestParam(required=false) BigDecimal maxPrice,
        @RequestParam(defaultValue="default") String sort
    ) {
        var q = new LambdaQueryWrapper<Product>().eq(Product::getActive, true);
        if (keyword != null && !keyword.isBlank())
            q.and(x -> x.like(Product::getName, keyword).or().like(Product::getDescription, keyword));
        if (categoryId != null) q.eq(Product::getCategoryId, categoryId);
        if (minPrice != null) q.ge(Product::getPrice, minPrice);
        if (maxPrice != null) q.le(Product::getPrice, maxPrice);
        if ("priceAsc".equals(sort)) q.orderByAsc(Product::getPrice);
        else if ("priceDesc".equals(sort)) q.orderByDesc(Product::getPrice);
        else q.orderByDesc(Product::getCreatedAt);
        return ApiResponse.ok(productMapper.selectPage(new Page<>(page, Math.min(size, 50)), q));
    }

    @GetMapping("/products/{id}")
    public ApiResponse<Product> detail(@PathVariable Long id) {
        Product product = productMapper.selectById(id);
        if (product == null || !Boolean.TRUE.equals(product.getActive())) throw new BizException(404, "商品不存在或已下架");
        return ApiResponse.ok(product);
    }
}

