package com.shiguang.market.entity;

import com.baomidou.mybatisplus.annotation.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;
    @NotBlank(message = "商品名称不能为空")
    private String name;
    @NotNull(message = "请选择分类")
    private Long categoryId;
    @NotNull @DecimalMin(value = "0.00", message = "价格不能为负数")
    private BigDecimal price;
    @NotNull @Min(value = 0, message = "库存不能为负数")
    private Integer stock;
    private String description;
    private String imageUrl;
    private String images;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

