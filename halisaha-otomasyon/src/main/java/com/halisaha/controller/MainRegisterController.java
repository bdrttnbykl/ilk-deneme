// MainRegisterController.java
package com.halisaha.controller;

import com.halisaha.factory.BusinessOwnerFactory;
import com.halisaha.factory.CustomerFactory;
import com.halisaha.factory.UserFactory;
import com.halisaha.model.BusinessOwner;
import com.halisaha.model.Customer;
import com.halisaha.repository.BusinessOwnerRepository;
import com.halisaha.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class MainRegisterController {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private BusinessOwnerRepository businessOwnerRepository;

    @GetMapping("/register")
    public String showSelectionPage() {
        return "register_select";
    }

    @GetMapping("/register/customer")
    public String showCustomerForm() {
        return "register_customer";
    }

    @GetMapping("/register/business")
    public String showBusinessOwnerForm() {
        return "register_business";
    }

    @PostMapping("/register")
    public String registerUser(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String userType,
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(required = false) String businessName
    ) {
        UserFactory factory;

        if (userType.equals("customer")) {
            factory = new CustomerFactory();
            Customer customer = (Customer) factory.createUser(name, email, password);
            customer.setPhoneNumber(phoneNumber);
            customerRepository.save(customer);
            return "redirect:/customers/login";

        } else if (userType.equals("businessOwner")) {
            factory = new BusinessOwnerFactory();
            BusinessOwner owner = (BusinessOwner) factory.createUser(name, email, password);
            owner.setBusinessName(businessName);

            long nextId = businessOwnerRepository.count() + 1;
            String tenantId = "halisaha_" + nextId;
            owner.setTenantId(tenantId);

            businessOwnerRepository.save(owner);
            return "redirect:/owners/login";
        }
        return "redirect:/login";
    }
}
