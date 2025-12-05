package com.Cybersoft.Final_Capstone.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Admin Host Management
 * Shows host information with their properties, bookings and revenue statistics
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HostManagementDTO {
    
    private Integer hostId;
    private String fullName;
    private String email;
    private String phone;
    private LocalDate joinedDate;
    
    /**
     * Number of properties owned by this host
     */
    private Integer propertiesCount;
    
    /**
     * Total number of bookings for all properties of this host
     */
    private Integer totalBookings;
    
    /**
     * Total revenue from all successful transactions (payment_status = 'SUCCESS')
     */
    private BigDecimal totalRevenue;
    
    /**
     * Current status of the host (ACTIVE, INACTIVE, etc.)
     */
    private String status;
}
