package com.realestate.valuation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MlPredictionPayload {

    private String location;

    @JsonProperty("area_sqft")
    private Double areaSqFt;

    private Integer bedrooms;
    private Integer bathrooms;

    @JsonProperty("amenities_score")
    private Double amenitiesScore;
}
