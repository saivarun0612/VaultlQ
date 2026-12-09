
package com.smartbank.smartbank.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.smartbank.smartbank.BankingService;
import com.smartbank.smartbank.TransferRequest;

import jakarta.servlet.http.HttpSession;

@Controller
public class TransferController {

    private final BankingService bankingService;

    public TransferController(BankingService bankingService) {
        this.bankingService = bankingService;
    }

    @GetMapping("/transfer")
    public String showTransferPage(HttpSession session, Model model) {

        if (session.getAttribute("customerId") == null) {
            return "redirect:/login";
        }

        model.addAttribute("transferRequest", new TransferRequest());

        return "transfer";
    }

    @PostMapping("/transfer")
    public String transferMoney(
            @ModelAttribute TransferRequest transferRequest,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long senderId = (Long) session.getAttribute("customerId");

        if (senderId == null) {
            return "redirect:/login";
        }

        try {
            bankingService.transfer(
                    senderId,
                    transferRequest.getReceiverAccountNumber(),
                    transferRequest.getAmount()
            );

            redirectAttributes.addFlashAttribute(
                    "success", "Money transferred successfully!"
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/transfer";
    }
}
