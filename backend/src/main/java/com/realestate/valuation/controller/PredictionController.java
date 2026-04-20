package com.realestate.valuation.controller;

import com.realestate.valuation.dto.*;
import com.realestate.valuation.service.PropertyService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/predictions")
@CrossOrigin(origins = "*")
public class PredictionController {

    private final PropertyService propertyService;

    public PredictionController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    @PostMapping("/predict")
    public PredictionResponse predict(@Valid @RequestBody PredictionRequest request) {
        return propertyService.predictAndPersist(request);
    }

    @PostMapping("/compare")
    public List<PredictionResponse> compare(@Valid @RequestBody ComparisonRequest request) {
        return propertyService.compareProperties(request);
    }

    @GetMapping("/trends")
    public List<TrendPointResponse> trends(
        @RequestParam String location,
        @RequestParam(defaultValue = "30") int days
    ) {
        return propertyService.getPriceTrends(location, days);
    }

    @GetMapping("/recommendations")
    public List<RecommendationResponse> recommendations(
        @RequestParam String location,
        @RequestParam Double areaSqFt,
        @RequestParam Integer bedrooms
    ) {
        return propertyService.recommendSimilar(location, areaSqFt, bedrooms);
    }

    @GetMapping("/ml-health")
    public Map<String, Object> mlHealth() {
        return propertyService.mlHealth();
    }
}
