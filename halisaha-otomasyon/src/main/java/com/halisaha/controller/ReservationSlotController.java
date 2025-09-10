package com.halisaha.controller;

import com.halisaha.config.TenantContext;
import com.halisaha.model.BusinessOwner;
import com.halisaha.model.ReservationSlot;
import com.halisaha.service.ReservationSlotService;
import com.halisaha.service.BusinessOwnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/slots")
public class ReservationSlotController {

    @Autowired
    private ReservationSlotService slotService;

    @Autowired
    private BusinessOwnerService ownerService;

    @GetMapping("/available")
    @ResponseBody
    public List<ReservationSlot> getAvailableSlots(@RequestParam String date) {
        List<ReservationSlot> slots = slotService.getSlotsByDate(date);
        return slots.stream()
                .filter(slot -> !slot.isBooked())
                .toList();
    }

    @GetMapping("/timetable")
    public String showTimetable(Model model) {
        List<ReservationSlot> allSlots = slotService.getAllSlots();
        model.addAttribute("slots", allSlots);
        return "slot_table";
    }

    @GetMapping("/form")
    public String showSlotForm(@RequestParam("ownerId") Long ownerId, Model model) {
        model.addAttribute("ownerId", ownerId);

        List<String> days = List.of(
                "2025-04-21", "2025-04-22", "2025-04-23",
                "2025-04-24", "2025-04-25", "2025-04-26", "2025-04-27"
        );

        List<String> hours = List.of(
                "08:00-09:00", "09:00-10:00", "10:00-11:00", "11:00-12:00",
                "12:00-13:00", "13:00-14:00", "14:00-15:00", "15:00-16:00",
                "16:00-17:00", "17:00-18:00", "18:00-19:00", "19:00-20:00",
                "20:00-21:00", "21:00-22:00", "22:00-23:00"
        );

        model.addAttribute("days", days);
        model.addAttribute("hours", hours);

        return "slot_form";
    }

    @PostMapping("/add")
    public String processSlotForm(@RequestParam("slots") List<String> slots, @RequestParam("ownerId") Long ownerId) {
        BusinessOwner owner = ownerService.findById(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("İşletmeci bulunamadı"));

        if (owner.getTenantId() == null) {
            throw new IllegalStateException("Tenant ID eksik");
        }

        TenantContext.setTenantId(owner.getTenantId());

        try {
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

            for (String slotStr : slots) {
                String[] parts = slotStr.split("\\|");
                String dateStr = parts[0];
                String timeStr = parts[1];

                String[] timeParts = timeStr.split("-");
                LocalDate date = LocalDate.parse(dateStr, dateFormatter);
                LocalTime startTime = LocalTime.parse(timeParts[0], timeFormatter);
                LocalTime endTime = LocalTime.parse(timeParts[1], timeFormatter);

                ReservationSlot slot = new ReservationSlot();
                slot.setSlotDate(date);
                slot.setStartTime(startTime);
                slot.setEndTime(endTime);
                slot.setBooked(false);
                slot.setOwner(owner);

                slotService.saveSlot(slot);
            }
        } finally {
            TenantContext.clear(); // ✅ DOĞRU
        }

        return "redirect:/customers/slots";
    }
}
