package com.halisaha.controller;

import com.halisaha.model.Customer;
import com.halisaha.model.ReservationSlot;
import com.halisaha.service.CustomerService;
import com.halisaha.service.ReservationSlotService;
import com.halisaha.dto.LoginRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private ReservationSlotService reservationSlotService;

    // ✅ Müşteri kayıt işlemi
    @PostMapping("/register")
    public String processRegister(@ModelAttribute Customer customer) {
        customerService.saveCustomer(customer);
        return "redirect:/customers/login";
    }

    // ✅ Login formunu gösterir
    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("loginRequest", new LoginRequest());
        return "login";
    }

    // ✅ Müşteri giriş yaparsa session'a ID yazılır ve işletme seçme ekranına yönlendirilir
    @PostMapping("/login")
    public String processLogin(@ModelAttribute LoginRequest request,
                               HttpSession session,
                               Model model) {

        Optional<Customer> customerOpt = customerService.findByEmail(request.getEmail());

        if (customerOpt.isPresent() && customerOpt.get().getPassword().equals(request.getPassword())) {
            Customer loggedInCustomer = customerOpt.get();

            session.setAttribute("customerId", loggedInCustomer.getId());

            // 🔥 Artık direkt takvime değil, işletme seçimi ekranına yönlendiriyoruz
            return "redirect:/owners/select-field";
        }

        model.addAttribute("error", "Geçersiz e-posta veya şifre.");
        return "login";
    }

    // ❗ Bu metodu artık kullanmıyoruz ama istersen kalsın
    @GetMapping("/slots")
    public String showAllSlots(Model model, HttpSession session) {
        List<ReservationSlot> allSlots = reservationSlotService.getAllSlots();
        model.addAttribute("slots", allSlots);

        Long activeCustomerId = (Long) session.getAttribute("customerId");
        model.addAttribute("activeCustomerId", activeCustomerId);

        return "customer_slots";
    }
}
