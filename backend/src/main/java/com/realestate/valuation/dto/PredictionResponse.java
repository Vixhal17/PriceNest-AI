package com.realestate.valuation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PredictionResponse {
    private Long propertyId;
    private Double predictedPrice;
    private Double pricePerSqFt;
    private String modelVersion;
    private String message;
}
