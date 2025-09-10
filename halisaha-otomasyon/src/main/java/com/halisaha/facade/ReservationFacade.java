package com.halisaha.facade;

import com.halisaha.config.TenantContext;
import com.halisaha.model.BusinessOwner;
import com.halisaha.model.Customer;
import com.halisaha.model.ReservationSlot;
import com.halisaha.service.BusinessOwnerService;
import com.halisaha.service.CustomerService;
import com.halisaha.service.ReservationSlotService;
import com.halisaha.strategy.PricingContext;
import com.halisaha.strategy.WeekdayPricingStrategy;
import com.halisaha.strategy.WeekendPricingStrategy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
public class ReservationFacade {

    private final CustomerService customerService;
    private final ReservationSlotService reservationSlotService;
    private final BusinessOwnerService businessOwnerService;

    public ReservationFacade(CustomerService customerService,
                             ReservationSlotService reservationSlotService,
                             BusinessOwnerService businessOwnerService) {
        this.customerService = customerService;
        this.reservationSlotService = reservationSlotService;
        this.businessOwnerService = businessOwnerService;
    }

    public void cancelSlot(Long slotId, Long customerId) {
        ReservationSlot slot = reservationSlotService.getById(slotId);
        if (slot == null || slot.getOwner() == null || slot.getOwner().getTenantId() == null)
            throw new IllegalStateException("İşletmeci bilgisi eksik");

        TenantContext.setTenantId(slot.getOwner().getTenantId());
        try {
            reservationSlotService.cancelReservation(slotId, customerId);
        } finally {
            TenantContext.clear();
        }
    }

    public void reserveSlot(Long customerId, Long slotId, Boolean hasExtras) {
        ReservationSlot slot = reservationSlotService.getById(slotId);
        if (slot == null || slot.getOwner() == null || slot.getOwner().getTenantId() == null)
            throw new IllegalStateException("İşletmeci bilgisi eksik");

        TenantContext.setTenantId(slot.getOwner().getTenantId());

        try {
            Customer customer = customerService.findById(customerId)
                    .orElseThrow(() -> new IllegalArgumentException("Müşteri bulunamadı"));

            if (slot.isBooked())
                throw new IllegalStateException("Slot zaten rezerve edilmiş");

            boolean isWeekend = isWeekend(slot.getSlotDate());
            boolean isEvening = isEvening(slot.getStartTime());
            boolean extras = hasExtras != null && hasExtras;

            PricingContext pricingContext = new PricingContext();
            pricingContext.setStrategy(isWeekend ? new WeekendPricingStrategy() : new WeekdayPricingStrategy());

            double price = pricingContext.calculatePrice(isWeekend, isEvening, extras);
            slot.setBooked(true);
            slot.setBookedBy(customer);
            slot.setTotalPrice(BigDecimal.valueOf(price));

            reservationSlotService.saveSlot(slot); // Buraya @Transactional olan service içinden erişim var artık
        } finally {
            TenantContext.clear();
        }
    }

    public void reserveSlot(Long customerId, Long slotId) {
        reserveSlot(customerId, slotId, false);
    }

    private boolean isWeekend(LocalDate date) {
        return date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY;
    }

    private boolean isEvening(LocalTime time) {
        return time.getHour() >= 18;
    }

    public List<ReservationSlot> getAvailableSlotsByDate(String date) {
        return reservationSlotService.getSlotsByDate(date).stream()
                .filter(slot -> !slot.isBooked())
                .toList();
    }

    public List<ReservationSlot> getSlotsByOwnerId(Long ownerId) {
        BusinessOwner owner = businessOwnerService.findById(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("İşletme bulunamadı"));

        TenantContext.setTenantId(owner.getTenantId());
        try {
            return reservationSlotService.getByOwnerId(ownerId);
        } finally {
            TenantContext.clear();
        }
    }

    public void saveMultipleSlots(List<String> slots, Long ownerId) {
        BusinessOwner owner = businessOwnerService.findById(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("İşletmeci bulunamadı"));

        if (owner.getTenantId() == null)
            throw new IllegalStateException("İşletmecinin tenantId bilgisi eksik");

        TenantContext.setTenantId(owner.getTenantId());
        try {
            for (String slotStr : slots) {
                String[] parts = slotStr.split("\\|");
                if (parts.length == 2) {
                    String date = parts[0];
                    String time = parts[1];
                    reservationSlotService.saveSlotWithOwner(date, time, ownerId);
                }
            }
        } finally {
            TenantContext.clear();
        }
    }

    public List<ReservationSlot> getAllSlots() {
        return reservationSlotService.getAllSlots();
    }

    public void activateCancelFunction(Long slotId, Long customerId) {
        cancelSlot(slotId, customerId);
    }
}
