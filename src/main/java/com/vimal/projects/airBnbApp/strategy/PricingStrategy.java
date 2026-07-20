package com.vimal.projects.airBnbApp.strategy;

import com.vimal.projects.airBnbApp.entity.Inventory;

import java.math.BigDecimal;

//IComponent

public interface PricingStrategy {
    BigDecimal calculatePrice(Inventory inventory);
}
