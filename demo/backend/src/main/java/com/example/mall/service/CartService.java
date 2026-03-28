package com.example.mall.service;

import com.example.mall.dto.CheckoutOutcome;
import com.example.mall.model.CartItem;
import com.example.mall.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 购物车业务逻辑（内存实现）。
 */
@Service
public class CartService {

    private static final Logger log = LoggerFactory.getLogger(CartService.class);

    private final Map<String, Map<Long, CartItem>> userCarts = new ConcurrentHashMap<>();
    private final ProductService productService;

    public CartService(ProductService productService) {
        this.productService = productService;
    }

    public List<CartItem> getCart(String username) {
        Map<Long, CartItem> cart = userCarts.get(username);
        if (cart == null || cart.isEmpty()) {
            return List.of();
        }
        return List.copyOf(cart.values());
    }

    public List<CartItem> addToCart(String username, Long productId, int quantity) {
        Product product = productService.getById(productId);
        if (product == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "商品不存在，productId=" + productId);
        }
        if (quantity <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "数量必须大于 0");
        }

        Map<Long, CartItem> cart = userCarts.computeIfAbsent(username, u -> new ConcurrentHashMap<>());
        CartItem item = cart.get(productId);
        if (item == null) {
            item = new CartItem();
            item.setProductId(productId);
            item.setProductName(product.getName());
            item.setPrice(product.getPrice());
            item.setQuantity(quantity);
            cart.put(productId, item);
        } else {
            item.setQuantity(item.getQuantity() + quantity);
        }
        return new ArrayList<>(cart.values());
    }

    public List<CartItem> updateQuantity(String username, Long productId, int quantity) {
        Map<Long, CartItem> cart = userCarts.get(username);
        if (cart == null || !cart.containsKey(productId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "购物车中没有该商品，productId=" + productId);
        }
        if (quantity <= 0) {
            cart.remove(productId);
        } else {
            cart.get(productId).setQuantity(quantity);
        }
        return new ArrayList<>(cart.values());
    }

    public List<CartItem> removeItem(String username, Long productId) {
        Map<Long, CartItem> cart = userCarts.get(username);
        if (cart != null) {
            cart.remove(productId);
        }
        return cart == null ? List.of() : new ArrayList<>(cart.values());
    }

    public CheckoutOutcome checkout(String username) {
        Map<Long, CartItem> cart = userCarts.get(username);
        if (cart == null || cart.isEmpty()) {
            return new CheckoutOutcome(BigDecimal.ZERO, List.of());
        }
        List<CartItem> lineItems = cart.values().stream()
                .map(this::copyCartItem)
                .toList();
        BigDecimal total = lineItems.stream()
                .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        cart.clear();
        log.info("用户结算成功，username={}, total={}", username, total);
        return new CheckoutOutcome(total, lineItems);
    }

    private CartItem copyCartItem(CartItem src) {
        CartItem c = new CartItem();
        c.setProductId(src.getProductId());
        c.setProductName(src.getProductName());
        c.setPrice(src.getPrice());
        c.setQuantity(src.getQuantity());
        return c;
    }
}
