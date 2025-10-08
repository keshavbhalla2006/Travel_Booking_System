package org.example.travel_booking_system.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.travel_booking_system.config.AmadeusConfig;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class FlightService {

    private final RestTemplate amadeusRestTemplate;  // use qualifier if multiple beans
    private final AmadeusConfig amadeusConfig;
    private final ObjectMapper objectMapper;

    public FlightService(RestTemplate amadeusRestTemplate, AmadeusConfig amadeusConfig) {
        this.amadeusRestTemplate = amadeusRestTemplate;
        this.amadeusConfig = amadeusConfig;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Step 1: Authenticate with Amadeus (get access token)
     */
    private String authenticate() throws Exception {
        String url = amadeusConfig.getApiUrl() + "/v1/security/oauth2/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        // ✅ Correct way: use MultiValueMap for form-data
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("grant_type", "client_credentials");
        params.add("client_id", amadeusConfig.getApiKey());
        params.add("client_secret", amadeusConfig.getApiSecret());

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

        ResponseEntity<String> response = amadeusRestTemplate.exchange(url, HttpMethod.POST, request, String.class);

        if (response.getStatusCode() == HttpStatus.OK) {
            JsonNode json = objectMapper.readTree(response.getBody());
            return json.get("access_token").asText();
        } else {
            throw new RuntimeException("❌ Failed to authenticate with Amadeus API: " + response.getBody());
        }
    }

    /**
     * Step 2: Search for flights
     */
    public JsonNode searchFlights(String origin, String destination, String date, int adults) throws Exception {
        String token = authenticate();

        String url = amadeusConfig.getApiUrl()
                + "/v2/shopping/flight-offers?originLocationCode=" + origin
                + "&destinationLocationCode=" + destination
                + "&departureDate=" + date
                + "&adults=" + adults
                + "&max=5"; // Limit results

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = amadeusRestTemplate.exchange(url, HttpMethod.GET, request, String.class);

        if (response.getStatusCode() == HttpStatus.OK) {
            JsonNode root = objectMapper.readTree(response.getBody());

            // ✅ Convert each flight price from USD to INR
            if (root.has("data")) {
                for (JsonNode offer : root.get("data")) {
                    JsonNode priceNode = offer.get("price");
                    if (priceNode != null && priceNode.has("total")) {
                        double usd = priceNode.get("total").asDouble();
                        double inr = convertUsdToInr(usd);

                        // replace the value (requires ObjectNode)
                        ((com.fasterxml.jackson.databind.node.ObjectNode) priceNode).put("total", String.format("%.2f", inr));
                        ((com.fasterxml.jackson.databind.node.ObjectNode) priceNode).put("currency", "INR");
                    }
                }
            }

            return root;
        } else {
            throw new RuntimeException("❌ Failed to fetch flight offers: " + response.getBody());
        }
    }

    // Helper: static conversion (use live API if needed)
    private double convertUsdToInr(double usd) {
        double conversionRate = 83.0; // 1 USD ≈ 83 INR (update as needed)
        return usd * conversionRate;
    }


    /**
     * Step 3: Search for cities/airports (for autocomplete)
     */
    public JsonNode searchLocations(String keyword) throws Exception {
        String token = authenticate();

        String url = amadeusConfig.getApiUrl()
                + "/v1/reference-data/locations?subType=CITY,AIRPORT&keyword="
                + URLEncoder.encode(keyword, StandardCharsets.UTF_8);

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = amadeusRestTemplate.exchange(url, HttpMethod.GET, request, String.class);

        if (response.getStatusCode() == HttpStatus.OK) {
            return objectMapper.readTree(response.getBody());
        } else {
            throw new RuntimeException("❌ Failed to fetch locations: " + response.getBody());
        }
    }
}
