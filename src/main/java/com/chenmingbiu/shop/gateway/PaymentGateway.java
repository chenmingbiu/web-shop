package com.chenmingbiu.shop.gateway;

import com.chenmingbiu.shop.model.Order;
import com.chenmingbiu.shop.model.Payment;

/**
 * 支付网关抽象。课程实验不接入真实支付渠道（需企业资质），
 * 默认实现为 {@link MockPaymentGateway} 模拟支付；将来接入真实渠道只需新增实现类，
 * OrderService 无需改动。
 */
public interface PaymentGateway {

    /**
     * 对订单发起一次支付，返回支付结果（含流水号、状态）。
     * 实现方不落库，落库由 OrderService 在事务内完成。
     */
    Payment pay(Order order, String method);
}
