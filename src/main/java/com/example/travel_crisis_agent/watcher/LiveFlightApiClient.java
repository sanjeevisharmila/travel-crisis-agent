package com.example.travel_crisis_agent.watcher;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
@Service
public class LiveFlightApiClient {
    private final RestClient restClient;
    private final String apiKey;
    private final String mode;

    public LiveFlightApiClient(
            @Value("${app.aviation.base-url}") String baseUrl,
            @Value("${app.aviation.api-key:}") String apiKey,
            @Value("${app.aviation.mode:live}") String mode) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
        this.apiKey = apiKey;
        this.mode = mode;
    }

    public int fetchArrivalDelayMinutes(String flightNumber) {
        if ("mock".equalsIgnoreCase(mode) || apiKey == null || apiKey.isBlank()) {
            return "AI-505".equalsIgnoreCase(flightNumber) ? 90 : 0;
        }

        // Strip hyphen ("AI-505" -> "AI505") for standard IATA API queries
        String iataCode = flightNumber.replace("-", "").trim();

        try {
            Map<String, Object> response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/flights")
                            .queryParam("access_key", apiKey)
                            .queryParam("flight_iata", iataCode)
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            if (response != null && response.get("data") instanceof List<?> dataList && !dataList.isEmpty()) {
                Object firstRecord = dataList.get(0);
                if (firstRecord instanceof Map<?, ?> flightMap
                        && flightMap.get("arrival") instanceof Map<?, ?> arrivalMap) {
                    Object delayObj = arrivalMap.get("delay");
                    if (delayObj instanceof Number delayNumber) {
                        return delayNumber.intValue();
                    }
                }
            }
        } catch (Exception ex) {
            System.err.println("[FLIGHT API] Error querying live status for " + iataCode + ": " + ex.getMessage());
        }

        return 0;
    }
}
