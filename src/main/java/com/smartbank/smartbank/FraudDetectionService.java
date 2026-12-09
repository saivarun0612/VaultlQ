
package com.smartbank.smartbank;

import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class FraudDetectionService {

    @Value("${FRAUD_API_URL:http://127.0.0.1:8000}")
    private String fraudApiUrl;

    public Map<String, Object> checkTransaction(
            BigDecimal amount, int transactionCount) throws Exception {

        String requestBody = """
                {
                    "amount": %s,
                    "transaction_count": %d
                }
                """.formatted(
                    amount.toPlainString(),
                    transactionCount
                );

        URL url = new URL(fraudApiUrl + "/predict");

        HttpURLConnection connection =
                (HttpURLConnection) url.openConnection();

        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(30000);
        connection.setRequestProperty(
                "Content-Type", "application/json");
        connection.setRequestProperty(
                "Accept", "application/json");

        try {
            byte[] data = requestBody.getBytes(StandardCharsets.UTF_8);

            connection.setFixedLengthStreamingMode(data.length);

            try (OutputStream output = connection.getOutputStream()) {
                output.write(data);
                output.flush();
            }

            int status = connection.getResponseCode();

            InputStream responseStream =
                    status >= 200 && status < 300
                    ? connection.getInputStream()
                    : connection.getErrorStream();

            String response;

            try (responseStream) {
                response = new String(
                        responseStream.readAllBytes(),
                        StandardCharsets.UTF_8);
            }

            System.out.println("Python API Response: " + response);

            if (status < 200 || status >= 300) {
                throw new IllegalStateException(
                        "Python API error: " + response);
            }

            Pattern predictionPattern = Pattern.compile(
                    "\"prediction\"\\s*:\\s*\"([^\"]+)\"");

            Matcher predictionMatcher =
                    predictionPattern.matcher(response);

            Pattern probabilityPattern = Pattern.compile(
                    "\"fraud_probability\"\\s*:\\s*([0-9.]+)");

            Matcher probabilityMatcher =
                    probabilityPattern.matcher(response);

            if (!predictionMatcher.find()
                    || !probabilityMatcher.find()) {
                throw new IllegalStateException(
                        "Prediction or probability missing: " + response);
            }

            Map<String, Object> result = new HashMap<>();

            result.put("amount", amount);
            result.put("prediction", predictionMatcher.group(1));
            result.put("fraudProbability",
                    Double.parseDouble(probabilityMatcher.group(1)));

            return result;

        } finally {
            connection.disconnect();
        }
    }
}
