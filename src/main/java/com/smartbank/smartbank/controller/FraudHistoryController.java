
package com.smartbank.smartbank.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.smartbank.smartbank.FraudPredictionRepository;

@Controller
public class FraudHistoryController {

    private final FraudPredictionRepository fraudPredictionRepository;

    public FraudHistoryController(
            FraudPredictionRepository fraudPredictionRepository) {
        this.fraudPredictionRepository = fraudPredictionRepository;
    }

    @GetMapping("/fraud-history")
    public String showFraudHistory(Model model) {

        model.addAttribute(
                "predictions",
                fraudPredictionRepository.findAllByOrderByTimestampDesc()
        );

        return "fraud-history";
    }
}
