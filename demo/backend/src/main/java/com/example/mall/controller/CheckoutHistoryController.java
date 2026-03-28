package com.example.mall.controller;

import com.example.mall.dto.CheckoutSurveyRequest;
import com.example.mall.model.CheckoutOrder;
import com.example.mall.service.CheckoutHistoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 结算历史与客户调查。
 */
@RestController
@RequestMapping("/api/checkout")
public class CheckoutHistoryController {

    private final CheckoutHistoryService checkoutHistoryService;

    public CheckoutHistoryController(CheckoutHistoryService checkoutHistoryService) {
        this.checkoutHistoryService = checkoutHistoryService;
    }

    @GetMapping("/history")
    public List<CheckoutOrder> history(Authentication authentication) {
        return checkoutHistoryService.listByUsername(authentication.getName());
    }

    @PostMapping("/orders/{orderId}/survey")
    public ResponseEntity<CheckoutOrder> submitSurvey(Authentication authentication,
                                                        @PathVariable Long orderId,
                                                        @Valid @RequestBody CheckoutSurveyRequest request) {
        CheckoutOrder updated = checkoutHistoryService.submitSurvey(
                orderId,
                authentication.getName(),
                request.getShoppingExperience(),
                request.getProductExperience());
        return ResponseEntity.ok(updated);
    }
}
