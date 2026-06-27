package com.bookswap.dto.seller;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SellerResponse {
    private UUID id;
    private String name;
    private String initials;
    private String university;
    private double rating;
    private int totalSales;
    private String responseTime;
    private String responseRate;
    private String memberSince;
}

