
package com.smartbank.smartbank.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.smartbank.smartbank.TransactionRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class TransactionController {

    private final TransactionRepository transactionRepository;

    public TransactionController(
            TransactionRepository transactionRepository) {

        this.transactionRepository = transactionRepository;
    }

    @GetMapping("/transactions")
    public String showTransactions(
            HttpSession session,
            Model model) {

        Long customerId =
                (Long) session.getAttribute("customerId");

        if (customerId == null) {
            return "redirect:/login";
        }

        model.addAttribute(
                "transactions",
                transactionRepository
                    .findByCustomerIdOrderByTimestampDesc(customerId)
        );

        return "transactions";
    }
}
