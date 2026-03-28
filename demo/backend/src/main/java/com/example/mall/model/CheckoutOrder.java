package com.example.mall.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * 一次结算记录（含可选的客户调查反馈）。
 */
public class CheckoutOrder {

    private Long id;
    private String username;
    private BigDecimal total;
    private Instant createdAt;
    private List<CartItem> items = new ArrayList<>();
    private String shoppingExperience;
    private String productExperience;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public void setItems(List<CartItem> items) {
        this.items = items;
    }

    public String getShoppingExperience() {
        return shoppingExperience;
    }

    public void setShoppingExperience(String shoppingExperience) {
        this.shoppingExperience = shoppingExperience;
    }

    public String getProductExperience() {
        return productExperience;
    }

    public void setProductExperience(String productExperience) {
        this.productExperience = productExperience;
    }

    public boolean isSurveySubmitted() {
        return shoppingExperience != null && !shoppingExperience.isBlank()
                && productExperience != null && !productExperience.isBlank();
    }
}
