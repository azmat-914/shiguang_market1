package com.shiguang.market.service;

import com.shiguang.market.dto.ShopDtos.OrderView;
import com.shiguang.market.entity.*;
import com.shiguang.market.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class MailService {
    private final JavaMailSender sender;
    private final UserMapper userMapper;
    private final NotifyLogMapper logMapper;
    @Value("${spring.mail.host:}") private String mailHost;

    public void orderPaid(Order order, OrderView view) {
        User user = userMapper.selectById(order.getUserId());
        String content = "订单 " + order.getOrderNo() + " 支付成功\n金额：¥" + order.getTotalAmount()
            + "\n收货地址：" + order.getAddress() + "\n商品：" +
            view.items().stream().map(i -> i.productName() + " × " + i.quantity()).toList();
        String status = "LOGGED";
        if (mailHost != null && !mailHost.isBlank()) {
            try {
                SimpleMailMessage mail = new SimpleMailMessage();
                mail.setTo(user.getEmail()); mail.setSubject("拾光集市订单确认"); mail.setText(content);
                sender.send(mail); status = "SENT";
            } catch (Exception e) { status = "FAILED"; log.warn("Order mail failed: {}", e.getMessage()); }
        } else log.info("Order notification: {}", content);
        NotifyLog record = new NotifyLog();
        record.setOrderId(order.getId()); record.setReceiverEmail(user.getEmail()); record.setContent(content);
        record.setSendStatus(status); record.setCreatedAt(LocalDateTime.now());
        logMapper.insert(record);
    }
}

