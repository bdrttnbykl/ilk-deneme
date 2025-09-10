package com.halisaha.controller;

import com.halisaha.config.TenantContext;
import com.halisaha.dto.LoginRequest;
import com.halisaha.model.BusinessOwner;
import com.halisaha.service.BusinessOwnerService;
import com.halisaha.service.ReservationSlotService;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.List;

@Controller
@RequestMapping("/owners")
public class BusinessOwnerController {

    @Autowired
    private BusinessOwnerService businessOwnerService;

    @Autowired
    private ReservationSlotService reservationSlotService;

    // 🔸 Giriş formunu gösterir
    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("loginRequest", new LoginRequest());
        return "owner_login";
    }

    // 🔸 Giriş kontrolü + tenant set
    @PostMapping("/login")
    public String processLogin(@ModelAttribute LoginRequest request, Model model, HttpSession session) {
        Optional<BusinessOwner> ownerOpt = businessOwnerService.findByEmail(request.getEmail());

        if (ownerOpt.isPresent() && ownerOpt.get().getPassword().equals(request.getPassword())) {
            BusinessOwner owner = ownerOpt.get();

            // Session'a yaz
            session.setAttribute("ownerId", owner.getId());
            session.setAttribute("tenantId", owner.getTenantId());

            // ✅ TenantContext üzerinden tenantId set edilir
            TenantContext.setTenantId(owner.getTenantId());

            model.addAttribute("ownerName", owner.getName());
            return "owner_welcome";
        } else {
            model.addAttribute("error", "Geçersiz e-posta veya şifre.");
            return "owner_login";
        }
    }

    // 🔹 Tüm işletmeleri listeleme (select box için)
    @GetMapping("/select-field")
    public String showFieldSelection(Model model) {
        TenantContext.setTenantId("halisaha_main"); // ✅ tenant'ı ayarla

        List<BusinessOwner> owners = businessOwnerService.getAll();
        model.addAttribute("owners", owners);

        TenantContext.clear(); // ✅ işlem bitti, temizle
        return "select_field";
    }

    // 🔹 Slot ekleme formu (giriş yapan işletmeciye göre)
    @GetMapping("/slots/form")
    public String showSlotForm(HttpSession session, Model model) {
        Long ownerId = (Long) session.getAttribute("ownerId");
        String tenantId = (String) session.getAttribute("tenantId");

        // ✅ tenantId set edilmeli
        TenantContext.setTenantId(tenantId);

        model.addAttribute("ownerId", ownerId);
        return "add_slot";
    }

    // 🔹 Slot verisini kaydeder
    @PostMapping("/slots/add")
    public String addSlot(@RequestParam String date,
                          @RequestParam String time,
                          @RequestParam Long ownerId,
                          HttpSession session) {
        String tenantId = (String) session.getAttribute("tenantId");
        TenantContext.setTenantId(tenantId);

        reservationSlotService.addSlot(date, time, ownerId);
        return "redirect:/owners/slots/form";
    }
}
