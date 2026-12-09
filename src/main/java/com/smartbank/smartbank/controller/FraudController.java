
package com.smartbank.smartbank.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.smartbank.smartbank.FraudDetectionService;
import com.smartbank.smartbank.FraudPrediction;
import com.smartbank.smartbank.FraudPredictionRepository;

@Controller
public class FraudController {

    private final FraudDetectionService fraudDetectionService;
    private final FraudPredictionRepository fraudPredictionRepository;

    public FraudController(
            FraudDetectionService fraudDetectionService,
            FraudPredictionRepository fraudPredictionRepository) {

        this.fraudDetectionService = fraudDetectionService;
        this.fraudPredictionRepository = fraudPredictionRepository;
    }

    @GetMapping("/fraud-check")
    public String showFraudCheckPage() {
        return "fraud-check";
    }

    @PostMapping("/fraud-check")
    public String checkFraud(
            @RequestParam BigDecimal amount,
            @RequestParam int transactionCount,
            Model model) {

        try {
            Map<String, Object> result =
                    fraudDetectionService.checkTransaction(
                            amount, transactionCount);

            String prediction = (String) result.get("prediction");

            double probability =
                    ((Number) result.get("fraudProbability")).doubleValue();

            String riskLevel;

            if (probability >= 70) {
                riskLevel = "High";
            } else if (probability >= 40) {
                riskLevel = "Medium";
            } else {
                riskLevel = "Low";
            }

            // Save prediction to MySQL
            FraudPrediction fraudPrediction = new FraudPrediction();

            fraudPrediction.setAmount(amount);
            fraudPrediction.setTransactionCount(transactionCount);
            fraudPrediction.setPrediction(prediction);
            fraudPrediction.setFraudProbability(probability);
            fraudPrediction.setRiskLevel(riskLevel);
            fraudPrediction.setTimestamp(LocalDateTime.now());

            fraudPredictionRepository.save(fraudPrediction);

            // Display result
            model.addAttribute("prediction", prediction);
            model.addAttribute("fraudProbability", probability);
            model.addAttribute("riskLevel", riskLevel);
            model.addAttribute("amount", amount);
            model.addAttribute("transactionCount", transactionCount);

        } catch (Exception e) {
            e.printStackTrace();

            model.addAttribute("error",
                    "Fraud detection service error: " + e.getMessage());
        }

        return "fraud-check";
    }
}
