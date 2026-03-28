package com.example.mall.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 客户调查：整体购物体验与商品体验。
 */
public class CheckoutSurveyRequest {

    @NotBlank
    @Size(max = 2000)
    private String shoppingExperience;

    @NotBlank
    @Size(max = 2000)
    private String productExperience;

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
}
