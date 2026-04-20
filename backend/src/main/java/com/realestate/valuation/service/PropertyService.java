package com.realestate.valuation.service;

import com.realestate.valuation.dto.*;
import com.realestate.valuation.model.PredictionRecord;
import com.realestate.valuation.model.PropertyRecord;
import com.realestate.valuation.repository.PredictionRepository;
import com.realestate.valuation.repository.PropertyRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PropertyService {

    private final MlClientService mlClientService;
    private final PropertyRepository propertyRepository;
    private final PredictionRepository predictionRepository;

    public PropertyService(
        MlClientService mlClientService,
        PropertyRepository propertyRepository,
        PredictionRepository predictionRepository
    ) {
        this.mlClientService = mlClientService;
        this.propertyRepository = propertyRepository;
        this.predictionRepository = predictionRepository;
    }

    public PredictionResponse predictAndPersist(PredictionRequest request) {
        PropertyRecord property = propertyRepository.save(PropertyRecord.builder()
            .location(request.getLocation())
            .areaSqFt(request.getAreaSqFt())
            .bedrooms(request.getBedrooms())
            .bathrooms(request.getBathrooms())
            .amenities(String.join(",", request.getAmenities()))
            .build());

        MlPredictionResponse mlResponse = mlClientService.predict(
            MlPredictionPayload.builder()
                .location(request.getLocation())
                .areaSqFt(request.getAreaSqFt())
                .bedrooms(request.getBedrooms())
                .bathrooms(request.getBathrooms())
                .amenitiesScore(calculateAmenitiesScore(request.getAmenities()))
                .build()
        );

        double predictedPrice = mlResponse.getPredictedPrice();
        double pricePerSqFt = predictedPrice / request.getAreaSqFt();

        predictionRepository.save(PredictionRecord.builder()
            .property(property)
            .predictedPrice(predictedPrice)
            .pricePerSqFt(pricePerSqFt)
            .modelVersion(mlResponse.getModelVersion())
            .build());

        return PredictionResponse.builder()
            .propertyId(property.getId())
            .predictedPrice(round2(predictedPrice))
            .pricePerSqFt(round2(pricePerSqFt))
            .modelVersion(mlResponse.getModelVersion())
            .message("Prediction generated successfully")
            .build();
    }

    public List<PredictionResponse> compareProperties(ComparisonRequest request) {
        List<PredictionResponse> responses = request.getProperties().stream()
            .map(this::predictAndPersist)
            .sorted(Comparator.comparing(PredictionResponse::getPredictedPrice).reversed())
            .collect(Collectors.toList());
        return responses;
    }

    public List<TrendPointResponse> getPriceTrends(String location, int days) {
        LocalDateTime from = LocalDateTime.now().minusDays(days);
        List<PredictionRecord> records = predictionRepository.findByLocationSince(location, from);

        Map<LocalDate, List<PredictionRecord>> byDate = records.stream()
            .collect(Collectors.groupingBy(r -> r.getCreatedAt().toLocalDate(), TreeMap::new, Collectors.toList()));

        List<TrendPointResponse> trend = new ArrayList<>();
        byDate.forEach((date, vals) -> {
            double avgPrice = vals.stream().mapToDouble(PredictionRecord::getPredictedPrice).average().orElse(0.0);
            double avgPpsf = vals.stream().mapToDouble(PredictionRecord::getPricePerSqFt).average().orElse(0.0);
            trend.add(TrendPointResponse.builder()
                .date(date.toString())
                .avgPredictedPrice(round2(avgPrice))
                .avgPricePerSqFt(round2(avgPpsf))
                .build());
        });

        return trend;
    }

    public List<RecommendationResponse> recommendSimilar(String location, double areaSqFt, int bedrooms) {
        List<PropertyRecord> candidates = propertyRepository.findTop50ByLocationIgnoreCaseOrderByCreatedAtDesc(location);

        List<RecommendationResponse> result = candidates.stream()
            .map(property -> {
                double areaDiff = Math.abs(property.getAreaSqFt() - areaSqFt) / Math.max(areaSqFt, 1.0);
                double bedDiff = Math.abs(property.getBedrooms() - bedrooms) * 0.25;
                double similarity = Math.max(0.0, 1.0 - (areaDiff + bedDiff));

                double predictedPrice = predictionRepository.findAll().stream()
                    .filter(p -> p.getProperty().getId().equals(property.getId()))
                    .max(Comparator.comparing(PredictionRecord::getCreatedAt))
                    .map(PredictionRecord::getPredictedPrice)
                    .orElse(0.0);

                return RecommendationResponse.builder()
                    .propertyId(property.getId())
                    .location(property.getLocation())
                    .areaSqFt(property.getAreaSqFt())
                    .bedrooms(property.getBedrooms())
                    .bathrooms(property.getBathrooms())
                    .predictedPrice(round2(predictedPrice))
                    .similarityScore(round2(similarity))
                    .build();
            })
            .sorted(Comparator.comparing(RecommendationResponse::getSimilarityScore).reversed())
            .limit(5)
            .toList();

        return result;
    }

    public Map<String, Object> mlHealth() {
        return mlClientService.health();
    }

    private double calculateAmenitiesScore(List<String> amenities) {
        if (amenities == null || amenities.isEmpty()) {
            return 0.0;
        }
        Set<String> weightedAmenities = Set.of("metro", "school", "hospital", "mall", "park", "office");
        long weightedCount = amenities.stream()
            .map(String::toLowerCase)
            .filter(weightedAmenities::contains)
            .count();
        return weightedCount;
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
