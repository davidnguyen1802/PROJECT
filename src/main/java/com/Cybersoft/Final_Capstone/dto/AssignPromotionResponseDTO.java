package com.Cybersoft.Final_Capstone.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO when admin assigns a promotion to a user
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignPromotionResponseDTO {
    
    private Integer userPromotionId;
    private Integer userId;
    private String userFullName;
    private String userEmail;
    private Integer promotionId;
    private String promotionCode;
    private String promotionName;
    private LocalDateTime assignedAt;
    private LocalDateTime expiresAt;
    private String status;
}
