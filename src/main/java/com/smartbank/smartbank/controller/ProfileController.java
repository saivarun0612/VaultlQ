
package com.smartbank.smartbank.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.smartbank.smartbank.Customer;
import com.smartbank.smartbank.CustomerRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class ProfileController {

    private final CustomerRepository customerRepository;

    public ProfileController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @GetMapping("/profile")
    public String showProfile(HttpSession session, Model model) {

        Long customerId = (Long) session.getAttribute("customerId");

        if (customerId == null) {
            return "redirect:/login";
        }

        Customer customer = customerRepository.findById(customerId)
                .orElse(null);

        if (customer == null) {
            session.invalidate();
            return "redirect:/login";
        }

        model.addAttribute("customer", customer);

        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(
            @RequestParam String fullName,
            @RequestParam String phone,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long customerId = (Long) session.getAttribute("customerId");

        if (customerId == null) {
            return "redirect:/login";
        }

        if (fullName == null || fullName.isBlank()
                || phone == null || !phone.matches("\\d{10}")) {
            redirectAttributes.addFlashAttribute(
                    "error", "Enter a valid name and 10-digit phone number!"
            );
            return "redirect:/profile";
        }

        Customer customer = customerRepository.findById(customerId)
                .orElse(null);

        if (customer == null) {
            session.invalidate();
            return "redirect:/login";
        }

        customer.setFullName(fullName.trim());
        customer.setPhone(phone);

        customerRepository.save(customer);

        session.setAttribute("customerName", customer.getFullName());

        redirectAttributes.addFlashAttribute(
                "success", "Profile updated successfully!"
        );

        return "redirect:/profile";
    }
}
