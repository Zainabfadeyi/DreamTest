package com.example.dreamtest.model.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@AllArgsConstructor
@Data
public class TopMerchantResponse {
    private String merchant_id;
    private BigDecimal total_volume;
}
