package com.example.mall.controller;

import com.example.mall.dto.CartItemAddRequest;
import com.example.mall.dto.CartItemQuantityRequest;
import com.example.mall.dto.CheckoutOutcome;
import com.example.mall.dto.CheckoutResponse;
import com.example.mall.model.CartItem;
import com.example.mall.model.CheckoutOrder;
import com.example.mall.service.CartService;
import com.example.mall.service.CheckoutHistoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 购物车与结算接口。
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private static final String CHECKOUT_SUCCESS_MESSAGE = "结算成功，感谢购买！";

    private final CartService cartService;
    private final CheckoutHistoryService checkoutHistoryService;

    public CartController(CartService cartService, CheckoutHistoryService checkoutHistoryService) {
        this.cartService = cartService;
        this.checkoutHistoryService = checkoutHistoryService;
    }

    @GetMapping
    public List<CartItem> getCart(Authentication authentication) {
        String username = authentication.getName();
        return cartService.getCart(username);
    }

    @PostMapping("/items")
    public List<CartItem> addItem(Authentication authentication,
            @Valid @RequestBody CartItemAddRequest request) {
        String username = authentication.getName();
        return cartService.addToCart(username, request.getProductId(), request.getQuantity());
    }

    @PutMapping("/items/{productId}")
    public List<CartItem> updateItem(Authentication authentication,
            @PathVariable Long productId,
            @Valid @RequestBody CartItemQuantityRequest request) {
        String username = authentication.getName();
        return cartService.updateQuantity(username, productId, request.getQuantity());
    }

    @DeleteMapping("/items/{productId}")
    public List<CartItem> removeItem(Authentication authentication, @PathVariable Long productId) {
        String username = authentication.getName();
        return cartService.removeItem(username, productId);
    }


    @PostMapping("/checkout")
    public ResponseEntity<CheckoutResponse> checkout(Authentication authentication) {
        String username = authentication.getName();
        CheckoutOutcome outcome = cartService.checkout(username);
        Long orderId = null;
        if (outcome.total().compareTo(BigDecimal.ZERO) > 0 && !outcome.lineItems().isEmpty()) {
            CheckoutOrder order = checkoutHistoryService.recordOrder(username, outcome.total(), outcome.lineItems());
            orderId = order.getId();
        }
        return ResponseEntity.ok(new CheckoutResponse(orderId, outcome.total(), CHECKOUT_SUCCESS_MESSAGE));
    }
}
