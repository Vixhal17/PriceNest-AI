package com.realestate.valuation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrendPointResponse {
    private String date;
    private Double avgPredictedPrice;
    private Double avgPricePerSqFt;
}
