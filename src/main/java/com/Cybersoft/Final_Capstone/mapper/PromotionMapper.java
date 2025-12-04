package com.Cybersoft.Final_Capstone.mapper;

import com.Cybersoft.Final_Capstone.Entity.Promotion;
import com.Cybersoft.Final_Capstone.dto.PromotionDTO;
import com.Cybersoft.Final_Capstone.repository.StatusRepository;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Collections;

@Data
public class PromotionMapper {
    public static PromotionDTO toDTO(Promotion promotion) {
        PromotionDTO dto = new PromotionDTO();
        dto.setId(promotion.getId());
        dto.setName(promotion.getName());
        dto.setCode(promotion.getCode());
        dto.setDescription(promotion.getDescription());

        // Map discount value and type
        BigDecimal discountValue = promotion.getDiscountValue();
        if (discountValue != null) {
            dto.setDiscountValue(discountValue.toString());
            dto.setDiscountType(promotion.getDiscountType() != null ? promotion.getDiscountType().toString() : "");
        }

        // Map dates
        dto.setStartDate(promotion.getStartDate());
        dto.setEndDate(promotion.getEndDate());

        // Map usage limits
        dto.setUsageLimit(promotion.getUsageLimit() != null ? promotion.getUsageLimit() : -1);
        dto.setTimesUsed(promotion.getTimesUsed() != null ? promotion.getTimesUsed() : 0);

        // Map timestamps
        dto.setCreatedAt(promotion.getCreatedAt());
        dto.setUpdatedAt(promotion.getUpdatedAt());

        // Map active status - Fix: check for "ACTIVE" (uppercase)
        dto.setActive(promotion.getStatus() != null && "ACTIVE".equalsIgnoreCase(promotion.getStatus().getName()));

        // Map user promotions - Fix: null-safe handling
        if (promotion.getUserPromotions() != null && !promotion.getUserPromotions().isEmpty()) {
            dto.setUserPromotions(promotion.getUserPromotions().stream()
                    .map(UserPromotionMapper::toDTO)
                    .toList());
        } else {
            dto.setUserPromotions(Collections.emptyList());
        }

        return dto;
    }
}
