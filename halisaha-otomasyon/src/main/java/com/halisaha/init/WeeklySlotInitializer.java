package com.halisaha.init;

import com.halisaha.model.BusinessOwner;
import com.halisaha.model.ReservationSlot;
import com.halisaha.repository.BusinessOwnerRepository;
import com.halisaha.repository.ReservationSlotRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
public class WeeklySlotInitializer implements CommandLineRunner {

    @Autowired
    private ReservationSlotRepository slotRepository;

    @Autowired
    private BusinessOwnerRepository ownerRepository;

    @Override
    public void run(String... args) {
        List<BusinessOwner> owners = ownerRepository.findAll();
        if (owners.isEmpty()) {
            System.out.println("❌ Hiç işletmeci yok. Slot eklenmedi.");
            return;
        }

        LocalDate startDate = LocalDate.of(2025, 5, 12);
        LocalDate endDate = startDate.plusDays(6); // 1 hafta

        for (BusinessOwner owner : owners) {
            for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
                LocalTime startTime = LocalTime.of(9, 0);

                for (int i = 0; i < 12; i++) {
                    LocalTime endTime = startTime.plusHours(1);

                    BigDecimal basePrice = BigDecimal.valueOf(150);
                    BigDecimal lightingPrice = (startTime.getHour() >= 17)
                            ? BigDecimal.valueOf(50)
                            : BigDecimal.ZERO;
                    BigDecimal totalPrice = basePrice.add(lightingPrice);

                    ReservationSlot slot = new ReservationSlot();
                    slot.setSlotDate(date);
                    slot.setStartTime(startTime);
                    slot.setEndTime(endTime);
                    slot.setBasePrice(basePrice);
                    slot.setLightingPrice(lightingPrice);
                    slot.setTotalPrice(totalPrice);
                    slot.setOwner(owner);
                    slot.setBooked(false);
                    slot.setBookedBy(null);

                    slotRepository.save(slot);
                    startTime = endTime;
                }
            }
            System.out.println("✅ İşletmeci ID " + owner.getId() + " için slotlar eklendi.");
        }

        System.out.println("🎯 Tüm işletmecilere haftalık slotlar başarıyla eklendi.");
    }
}
