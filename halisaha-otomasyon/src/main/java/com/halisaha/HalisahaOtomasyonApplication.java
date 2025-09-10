package com.halisaha;

import com.halisaha.model.ReservationSlot;
import com.halisaha.repository.ReservationSlotRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.time.LocalTime;
import java.math.BigDecimal;

@SpringBootApplication
public class HalisahaOtomasyonApplication {

    public static void main(String[] args) {
        SpringApplication.run(HalisahaOtomasyonApplication.class, args);
    }

    @Bean
    CommandLineRunner run(ReservationSlotRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                LocalDate date = LocalDate.of(2025, 5, 3); // 3 Mayıs 2025

                for (int hour = 8; hour < 23; hour++) {
                    LocalTime startTime = LocalTime.of(hour, 0);
                    LocalTime endTime = startTime.plusHours(1);

                    BigDecimal basePrice = BigDecimal.valueOf(150);
                    BigDecimal lightingPrice = (hour >= 17) ? BigDecimal.valueOf(50) : BigDecimal.ZERO;
                    BigDecimal totalPrice = basePrice.add(lightingPrice);

                    ReservationSlot slot = new ReservationSlot();
                    slot.setSlotDate(date);
                    slot.setStartTime(startTime);
                    slot.setEndTime(endTime);
                    slot.setBasePrice(basePrice);
                    slot.setLightingPrice(lightingPrice);
                    slot.setTotalPrice(totalPrice);
                    slot.setBooked(false);

                    repository.save(slot);
                }

                System.out.println("📅 3 Mayıs 2025 için saatlik slotlar başarıyla eklendi.");
            }
        };
    }
}
