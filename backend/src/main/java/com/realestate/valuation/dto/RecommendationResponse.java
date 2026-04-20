package com.realestate.valuation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecommendationResponse {
    private Long propertyId;
    private String location;
    private Double areaSqFt;
    private Integer bedrooms;
    private Integer bathrooms;
    private Double predictedPrice;
    private Double similarityScore;
}
