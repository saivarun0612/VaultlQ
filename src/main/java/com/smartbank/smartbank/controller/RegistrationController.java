
package com.smartbank.smartbank.controller;

import java.math.BigDecimal;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.smartbank.smartbank.Customer;
import com.smartbank.smartbank.CustomerRepository;

@Controller
public class RegistrationController {

    private final CustomerRepository customerRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public RegistrationController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @GetMapping("/register")
    public String showRegisterPage() {
        return "register";
    }

    @PostMapping("/register")
    public String registerCustomer(
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            Model model) {

        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match!");
            return "register";
        }

        if (customerRepository.existsByEmail(email)) {
            model.addAttribute("error", "Email already registered!");
            return "register";
        }

        Customer customer = new Customer();

        customer.setFullName(fullName);
        customer.setEmail(email);
        customer.setPhone(phone);
        customer.setPassword(passwordEncoder.encode(password));

        // Set initial account balance
        customer.setBalance(BigDecimal.ZERO);

        // Save customer first to generate customer ID
        customerRepository.save(customer);

        // Generate unique bank account number
        String accountNumber = String.format(
                "SB%d", 1000000000L + customer.getId()
        );

        customer.setAccountNumber(accountNumber);

        // Save generated account number
        customerRepository.save(customer);

        return "redirect:/register?success";
    }
}
