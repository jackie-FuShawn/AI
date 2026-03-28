package com.example.mall.dto;

import java.math.BigDecimal;

/**
 * 结算结果（含新生成的订单 id，便于跳转结算页）。
 */
public class CheckoutResponse {

    private final Long orderId;
    private final BigDecimal total;
    private final String message;

    public CheckoutResponse(Long orderId, BigDecimal total, String message) {
        this.orderId = orderId;
        this.total = total;
        this.message = message;
    }

    public Long getOrderId() {
        return orderId;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getMessage() {
        return message;
    }
}
