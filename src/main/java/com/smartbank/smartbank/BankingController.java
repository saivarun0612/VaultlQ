
package com.smartbank.smartbank.controller;

import java.math.BigDecimal;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.smartbank.smartbank.BankingService;

import jakarta.servlet.http.HttpSession;

@Controller
public class BankingController {

    private final BankingService bankingService;

    public BankingController(BankingService bankingService) {
        this.bankingService = bankingService;
    }

    @PostMapping("/deposit")
    public String deposit(
            @RequestParam BigDecimal amount,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long customerId = (Long) session.getAttribute("customerId");

        if (customerId == null) {
            return "redirect:/login";
        }

        try {
            bankingService.deposit(customerId, amount);
            redirectAttributes.addFlashAttribute(
                    "success", "Deposit successful!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/dashboard";
    }

    @PostMapping("/withdraw")
    public String withdraw(
            @RequestParam BigDecimal amount,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long customerId = (Long) session.getAttribute("customerId");

        if (customerId == null) {
            return "redirect:/login";
        }

        try {
            bankingService.withdraw(customerId, amount);
            redirectAttributes.addFlashAttribute(
                    "success", "Withdrawal successful!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/dashboard";
    }
}
