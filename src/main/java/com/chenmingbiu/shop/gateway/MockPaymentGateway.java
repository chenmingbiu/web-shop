package com.chenmingbiu.shop.gateway;

import com.chenmingbiu.shop.model.Order;
import com.chenmingbiu.shop.model.Payment;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 模拟支付网关：不调用任何外部渠道，直接返回“支付成功”的流水。
 */
@Component
public class MockPaymentGateway implements PaymentGateway {

    private static final AtomicLong SEQ = new AtomicLong();

    /** 模拟支付：直接返回“支付成功”流水（流水号 PAY+时间戳+序号） */
    @Override
    public Payment pay(Order order, String method) {
        Payment p = new Payment();
        p.setOrderId(order.getId());
        p.setPaymentNo("PAY" + System.currentTimeMillis() + String.format("%03d", SEQ.incrementAndGet() % 1000));
        p.setMethod(method == null || method.isBlank() ? "mock" : method);
        p.setAmount(order.getTotalAmount());
        p.setStatus("success");
        p.setPaidAt(new Date());
        return p;
    }
}
