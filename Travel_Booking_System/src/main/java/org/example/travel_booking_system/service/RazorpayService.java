package org.example.travel_booking_system.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.apache.commons.codec.binary.Hex;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Service
public class RazorpayService {

    private final RestTemplate restTemplate;
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${razorpay.key}")
    private String razorpayKey;

    @Value("${razorpay.secret}")
    private String razorpaySecret;

    public RazorpayService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public JsonNode createOrder(BigDecimal amountMajor, String currency, String receipt) throws Exception {
        // Razorpay amount in smallest unit (for INR multiply by 100)
        long amountPaise = amountMajor.multiply(new BigDecimal(100)).longValue();

        String url = "https://api.razorpay.com/v1/orders";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBasicAuth(razorpayKey, razorpaySecret);

        Map<String, Object> body = new HashMap<>();
        body.put("amount", amountPaise);
        body.put("currency", currency);
        body.put("receipt", receipt);
        body.put("payment_capture", 1);

        HttpEntity<String> req = new HttpEntity<>(mapper.writeValueAsString(body), headers);
        ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.POST, req, String.class);

        if (!resp.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Razorpay order creation failed: " + resp.getBody());
        }
        return mapper.readTree(resp.getBody());
    }


    public boolean verifySignature(String orderId, String paymentId, String signature) throws Exception {
        String payload = orderId + "|" + paymentId;

        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(razorpaySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(secretKeySpec);

        byte[] computed = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));

        // ✅ Java 17+: convert bytes to hex string
        String expected = Hex.encodeHexString(computed);

        return expected.equals(signature);
    }

    public String getKey() {
        return razorpayKey;
    }
}
