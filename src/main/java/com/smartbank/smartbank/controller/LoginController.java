
package com.smartbank.smartbank.controller;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.smartbank.smartbank.Customer;
import com.smartbank.smartbank.CustomerRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    private final CustomerRepository customerRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public LoginController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String loginCustomer(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        Customer customer = customerRepository.findByEmail(email)
                .orElse(null);

        if (customer == null ||
                !passwordEncoder.matches(password, customer.getPassword())) {

            model.addAttribute("error",
                    "Invalid email or password!");

            return "login";
        }

        session.setAttribute("customerId", customer.getId());
        session.setAttribute("customerName", customer.getFullName());

        return "redirect:/dashboard";
    }
}
