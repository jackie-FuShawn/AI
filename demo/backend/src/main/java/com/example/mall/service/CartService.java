package com.example.mall.service;

import com.example.mall.model.CartItem;
import com.example.mall.model.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CartService {

    private final Map<String, Map<Long, CartItem>> userCarts = new ConcurrentHashMap<>();
    private final ProductService productService;

    public CartService(ProductService productService) {
        this.productService = productService;
    }

    public List<CartItem> getCart(String username) {
        return new ArrayList<>(userCarts
                .getOrDefault(username, new HashMap<>())
                .values());
    }

    public List<CartItem> addToCart(String username, Long productId, int quantity) {
        Product product = productService.getById(productId);
        if (product == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("数量必须大于 0");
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
            throw new IllegalArgumentException("购物车中没有该商品");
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

    public BigDecimal checkout(String username) {
        Map<Long, CartItem> cart = userCarts.get(username);
        if (cart == null || cart.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = cart.values().stream()
                .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        cart.clear();
        return total;
    }
}

