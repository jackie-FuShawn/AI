package com.example.mall.service;

import com.example.mall.model.CartItem;
import com.example.mall.model.CheckoutOrder;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 用户结算历史（内存存储）。
 */
@Service
public class CheckoutHistoryService {

    private final Map<Long, CheckoutOrder> ordersById = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public CheckoutOrder recordOrder(String username, BigDecimal total, List<CartItem> lineItems) {
        CheckoutOrder order = new CheckoutOrder();
        long id = idGenerator.getAndIncrement();
        order.setId(id);
        order.setUsername(username);
        order.setTotal(total);
        order.setCreatedAt(Instant.now());
        order.setItems(copyLineItems(lineItems));
        ordersById.put(id, order);
        return order;
    }

    public List<CheckoutOrder> listByUsername(String username) {
        return ordersById.values().stream()
                .filter(o -> username.equals(o.getUsername()))
                .sorted(Comparator.comparing(CheckoutOrder::getCreatedAt).reversed())
                .map(this::copyOrderForResponse)
                .collect(Collectors.toList());
    }

    public CheckoutOrder getByIdForUser(Long orderId, String username) {
        CheckoutOrder order = ordersById.get(orderId);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "订单不存在，orderId=" + orderId);
        }
        if (!username.equals(order.getUsername())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "无权访问该订单");
        }
        return order;
    }

    public CheckoutOrder submitSurvey(Long orderId, String username,
                                      String shoppingExperience, String productExperience) {
        CheckoutOrder order = getByIdForUser(orderId, username);
        if (order.isSurveySubmitted()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "该订单已提交过调查问卷");
        }
        order.setShoppingExperience(shoppingExperience);
        order.setProductExperience(productExperience);
        return copyOrderForResponse(order);
    }

    private List<CartItem> copyLineItems(List<CartItem> source) {
        List<CartItem> list = new ArrayList<>();
        for (CartItem src : source) {
            CartItem c = new CartItem();
            c.setProductId(src.getProductId());
            c.setProductName(src.getProductName());
            c.setPrice(src.getPrice());
            c.setQuantity(src.getQuantity());
            list.add(c);
        }
        return list;
    }

    private CheckoutOrder copyOrderForResponse(CheckoutOrder src) {
        CheckoutOrder o = new CheckoutOrder();
        o.setId(src.getId());
        o.setUsername(src.getUsername());
        o.setTotal(src.getTotal());
        o.setCreatedAt(src.getCreatedAt());
        o.setItems(copyLineItems(src.getItems()));
        o.setShoppingExperience(src.getShoppingExperience());
        o.setProductExperience(src.getProductExperience());
        return o;
    }
}
