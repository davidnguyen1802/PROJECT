package com.Cybersoft.Final_Capstone.scheduler;

import com.Cybersoft.Final_Capstone.Entity.Promotion;
import com.Cybersoft.Final_Capstone.Entity.Status;
import com.Cybersoft.Final_Capstone.repository.PromotionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
public class PromotionScheduler {

    @Autowired
    private PromotionRepository promotionRepository;

    // Chạy mỗi ngày lúc 00:00
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void expirePromotions() {
        log.info("Checking for expired promotions...");

        LocalDateTime now = LocalDateTime.now();

        // Tìm tất cả promotions ACTIVE đã hết hạn
        List<Promotion> expiredPromotions = promotionRepository.findAll().stream()
                .filter(p -> p.getStatus().getId() == 1) // ACTIVE
                .filter(p -> p.getEndDate() != null && now.isAfter(p.getEndDate()))
                .toList();

        if (!expiredPromotions.isEmpty()) {
            log.info("Found {} expired promotions", expiredPromotions.size());

            for (Promotion promotion : expiredPromotions) {
                promotion.setStatus(new Status(2)); // INACTIVE
                promotionRepository.save(promotion);
                log.info("Expired: {} ({})", promotion.getName(), promotion.getCode());
            }
        } else {
            log.info("No expired promotions -- GOOD");
        }
    }
}

