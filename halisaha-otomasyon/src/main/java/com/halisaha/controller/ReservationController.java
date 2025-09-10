package com.halisaha.controller;

import com.halisaha.config.TenantContext;
import com.halisaha.facade.ReservationFacade;
import com.halisaha.model.BusinessOwner;
import com.halisaha.model.ReservationSlot;
import com.halisaha.service.BusinessOwnerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/reservations")
public class ReservationController {

    @Autowired
    private ReservationFacade reservationFacade;

    @Autowired
    private BusinessOwnerService ownerService;

    // Ana sayfa yönlendirmesi
    @GetMapping("/view")
    public String showSlots(@RequestParam Long customerId, Model model) {
        model.addAttribute("activeCustomerId", customerId);
        return "redirect:/reservations/calendar?ownerId=1";
    }

    // Slot rezervasyonu (POST olması daha güvenlidir)
    @PostMapping("/book")
    public String bookSlot(@RequestParam Long slotId,
                           @RequestParam Long customerId,
                           @RequestParam Long ownerId,
                           @RequestParam(required = false) boolean hasExtras) {

        BusinessOwner owner = ownerService.findById(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("İşletme bulunamadı"));
        TenantContext.setTenantId(owner.getTenantId());

        try {
            reservationFacade.reserveSlot(customerId, slotId, hasExtras);
        } finally {
            TenantContext.clear();
        }

        return "redirect:/reservations/calendar?ownerId=" + ownerId;
    }

    // Rezervasyon iptali
    @PostMapping("/cancel")
    public String cancelSlot(@RequestParam Long slotId,
                             @RequestParam Long ownerId,
                             HttpSession session) {

        Long customerId = (Long) session.getAttribute("customerId");

        if (customerId == null) {
            throw new IllegalStateException("Giriş yapılmamış. Oturum geçersiz.");
        }

        BusinessOwner owner = ownerService.findById(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("İşletme bulunamadı"));
        TenantContext.setTenantId(owner.getTenantId());

        try {
            reservationFacade.cancelSlot(slotId, customerId);
        } finally {
            TenantContext.clear();
        }

        return "redirect:/reservations/calendar?ownerId=" + ownerId;
    }

    // Belirli güne ait boş slotlar
    @GetMapping("/slots/by-date")
    @ResponseBody
    public List<ReservationSlot> getSlotsByDate(@RequestParam String date) {
        return reservationFacade.getAvailableSlotsByDate(date);
    }

    // Takvimi göster
    @GetMapping("/calendar")
    public String showCalendar(@RequestParam Long ownerId, HttpSession session, Model model) {
        Long customerId = (Long) session.getAttribute("customerId");

        BusinessOwner owner = ownerService.findById(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("İşletme bulunamadı"));
        TenantContext.setTenantId(owner.getTenantId());

        List<ReservationSlot> slots;
        try {
            slots = reservationFacade.getSlotsByOwnerId(ownerId);
        } finally {
            TenantContext.clear();
        }

        model.addAttribute("slots", slots);
        model.addAttribute("selectedOwnerId", ownerId);
        model.addAttribute("activeCustomerId", customerId);
        return "customer_slots";
    }

    // Slot ekleme formu (GET)
    @GetMapping("/form")
    public String showSlotForm(@RequestParam Long ownerId, Model model) {
        List<String> days = List.of("2025-05-10", "2025-05-11", "2025-05-12");
        List<String> hours = List.of(
                "08:00", "09:00", "10:00", "11:00", "12:00",
                "13:00", "14:00", "15:00", "16:00", "17:00",
                "18:00", "19:00", "20:00", "21:00", "22:00"
        );
        model.addAttribute("days", days);
        model.addAttribute("hours", hours);
        model.addAttribute("ownerId", ownerId);
        return "slot_form";
    }

    // Slot ekleme işlemi (POST)
    @PostMapping("/add")
    public String processSlotForm(@RequestParam("slots") List<String> slots,
                                  @RequestParam Long ownerId) {

        BusinessOwner owner = ownerService.findById(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("İşletme bulunamadı"));
        TenantContext.setTenantId(owner.getTenantId());

        try {
            reservationFacade.saveMultipleSlots(slots, ownerId);
        } finally {
            TenantContext.clear();
        }

        return "redirect:/reservations/calendar?ownerId=" + ownerId;
    }
}
