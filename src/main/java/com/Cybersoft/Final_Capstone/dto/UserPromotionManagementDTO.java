package com.Cybersoft.Final_Capstone.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Admin Promotion Management - User Statistics
 * Shows user information with their promotion usage and spending
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPromotionManagementDTO {
    
    private Integer userId;
    private String fullName;
    private String email;
    
    /**
     * Number of promotions assigned to this user
     */
    private Integer promotionsCount;
    
    /**
     * Number of bookings made by this user
     */
    private Integer bookingsCount;
    
    /**
     * Total amount spent by user (from transactions)
     */
    private BigDecimal totalSpent;
    
    /**
     * Current status of the user (ACTIVE, INACTIVE, etc.)
     */
    private String status;
    
    /**
     * List of promotion codes currently assigned to user
     */
    private List<String> currentPromotions;
}
