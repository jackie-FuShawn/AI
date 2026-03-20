package com.example.mall.controller;

import com.example.mall.model.CartItem;
import com.example.mall.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public List<CartItem> getCart(Authentication authentication) {
        String username = authentication.getName();
        return cartService.getCart(username);
    }

    @PostMapping("/items")
    public List<CartItem> addItem(Authentication authentication, @RequestBody Map<String, Object> body) {
        String username = authentication.getName();
        Long productId = ((Number) body.get("productId")).longValue();
        int quantity = ((Number) body.get("quantity")).intValue();
        return cartService.addToCart(username, productId, quantity);
    }

    @PutMapping("/items/{productId}")
    public List<CartItem> updateItem(Authentication authentication,
                                     @PathVariable Long productId,
                                     @RequestBody Map<String, Object> body) {
        String username = authentication.getName();
        int quantity = ((Number) body.get("quantity")).intValue();
        return cartService.updateQuantity(username, productId, quantity);
    }

    @DeleteMapping("/items/{productId}")
    public List<CartItem> removeItem(Authentication authentication, @PathVariable Long productId) {
        String username = authentication.getName();
        return cartService.removeItem(username, productId);
    }

    @PostMapping("/checkout")
    public ResponseEntity<Map<String, Object>> checkout(Authentication authentication) {
        String username = authentication.getName();
        BigDecimal total = cartService.checkout(username);
        return ResponseEntity.ok(Map.of(
                "total", total,
                "message", "结算成功，感谢购买！"
        ));
    }
}

