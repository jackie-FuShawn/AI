package com.example.mall.dto;

import com.example.mall.model.CartItem;

import java.math.BigDecimal;
import java.util.List;

/**
 * 结算完成后的金额与行项目快照（购物车已清空）。
 */
public record CheckoutOutcome(BigDecimal total, List<CartItem> lineItems) {
}
