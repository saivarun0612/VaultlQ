
package com.smartbank.smartbank.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.smartbank.smartbank.Customer;
import com.smartbank.smartbank.CustomerRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class DashboardController {

    private final CustomerRepository customerRepository;

    public DashboardController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model) {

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

        return "dashboard";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
