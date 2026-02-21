package com.example.dreamtest.model.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

public class MonthlyActiveMerchantsResponse {
    @JsonProperty("monthly_active_merchants")
    private Map<String, Long> data;
}
