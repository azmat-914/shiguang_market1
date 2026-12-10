package com.shiguang.market.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("notify_log")
public class NotifyLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String receiverEmail;
    private String content;
    private String sendStatus;
    private LocalDateTime createdAt;
}

