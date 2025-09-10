package com.halisaha.strategy;

public interface IReservationPricingStrategy {
    double calculatePrice(boolean isWeekend, boolean isEvening, boolean hasExtras);
}
