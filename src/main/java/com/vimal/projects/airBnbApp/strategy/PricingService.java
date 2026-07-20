package com.vimal.projects.airBnbApp.strategy;

import com.vimal.projects.airBnbApp.entity.Inventory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PricingService {

    public BigDecimal calculateDynamicPricing(Inventory inventory){

    PricingStrategy pricingStrategy=new BasePricingStrategy();

    //apply the aditional strategies
        pricingStrategy=new SurgePricingStrategy(pricingStrategy);
        pricingStrategy= new OccupancyPricingStrategy(pricingStrategy);
        pricingStrategy= new UrgencyPricingStrategy(pricingStrategy);
        pricingStrategy= new HolidayPricingStrategy(pricingStrategy);

        return pricingStrategy.calculatePrice(inventory);
    }

    //Return the sum of price of this inventory
    public BigDecimal calculateTotalPrice(List<Inventory> inventoryList){

//                System.out.println(inventoryList.getFirst().getPrice());

        return inventoryList.stream()
                .map(inventory -> calculateDynamicPricing(inventory))
                .reduce(BigDecimal.ZERO,BigDecimal::add);
    }

}
