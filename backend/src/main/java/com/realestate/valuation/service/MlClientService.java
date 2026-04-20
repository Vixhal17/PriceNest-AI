package com.realestate.valuation.service;

import com.realestate.valuation.dto.MlPredictionPayload;
import com.realestate.valuation.dto.MlPredictionResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class MlClientService {

    private final RestTemplate restTemplate;

    @Value("${ml.service.base-url}")
    private String mlServiceBaseUrl;

    public MlClientService() {
        this.restTemplate = new RestTemplate();
    }

    public MlPredictionResponse predict(MlPredictionPayload payload) {
        String url = mlServiceBaseUrl + "/predict";
        ResponseEntity<MlPredictionResponse> response =
            restTemplate.postForEntity(url, payload, MlPredictionResponse.class);
        return response.getBody();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public Map<String, Object> health() {
        String url = mlServiceBaseUrl + "/health";
        ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
        Map<String, Object> body = response.getBody();
        return body != null ? body : Map.of();
    }
}
