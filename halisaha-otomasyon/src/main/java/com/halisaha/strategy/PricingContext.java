package com.halisaha.strategy;

public class PricingContext {
    private IReservationPricingStrategy strategy;

    public void setStrategy(IReservationPricingStrategy strategy) {
        this.strategy = strategy;
    }

    public double calculatePrice(boolean isWeekend, boolean isEvening, boolean hasExtras) {
        return strategy.calculatePrice(isWeekend, isEvening, hasExtras);
    }
}
