package com.Cybersoft.Final_Capstone.service.Imp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Cybersoft.Final_Capstone.Entity.Booking;
import com.Cybersoft.Final_Capstone.Entity.Promotion;
import com.Cybersoft.Final_Capstone.Entity.Property;
import com.Cybersoft.Final_Capstone.Entity.Role;
import com.Cybersoft.Final_Capstone.Entity.Status;
import com.Cybersoft.Final_Capstone.Entity.UserAccount;
import com.Cybersoft.Final_Capstone.Entity.UserPromotion;
import com.Cybersoft.Final_Capstone.Entity.UserReview;
import com.Cybersoft.Final_Capstone.dto.BookingDTO;
import com.Cybersoft.Final_Capstone.dto.HostStatisticsDTO;
import com.Cybersoft.Final_Capstone.dto.PromotionDTO;
import com.Cybersoft.Final_Capstone.dto.PropertyDTO;
import com.Cybersoft.Final_Capstone.dto.ReviewDTO;
import com.Cybersoft.Final_Capstone.dto.UpdateUserDTO;
import com.Cybersoft.Final_Capstone.dto.UserAccountDTO;
import com.Cybersoft.Final_Capstone.dto.UserPromotionDTO;
import com.Cybersoft.Final_Capstone.dto.UserPromotionManagementDTO;
import com.Cybersoft.Final_Capstone.exception.DataNotFoundException;
import com.Cybersoft.Final_Capstone.mapper.BookingMapper;
import com.Cybersoft.Final_Capstone.mapper.PropertyMapper;
import com.Cybersoft.Final_Capstone.mapper.UserAccountMapper;
import com.Cybersoft.Final_Capstone.repository.BookingRepository;
import com.Cybersoft.Final_Capstone.repository.PromotionRepository;
import com.Cybersoft.Final_Capstone.repository.PropertyRepository;
import com.Cybersoft.Final_Capstone.repository.RoleRepository;
import com.Cybersoft.Final_Capstone.repository.StatusRepository;
import com.Cybersoft.Final_Capstone.repository.TransactionRepository;
import com.Cybersoft.Final_Capstone.repository.UserAccountRepository;
import com.Cybersoft.Final_Capstone.repository.UserPromotionRepository;
import com.Cybersoft.Final_Capstone.repository.UserReviewRepository;
import com.Cybersoft.Final_Capstone.service.AdminService;

@Service
public class AdminServiceImp implements AdminService {

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PromotionRepository promotionRepository;

    @Autowired
    private UserReviewRepository userReviewRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private StatusRepository statusRepository;
    
    @Autowired
    private UserPromotionRepository userPromotionRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;

    // ==================== Dashboard & Statistics ====================

    @Override
    public Map<String, Object> getDashboardStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // User statistics
        long totalUsers = userAccountRepository.count();
        long activeUsers = userAccountRepository.findAll().stream()
                .filter(u -> "ACTIVE".equals(u.getStatus().getName()))
                .count();
        long hostsCount = userAccountRepository.findAll().stream()
                .filter(u -> "HOST".equals(u.getRole().getName()))
                .count();
        long guestsCount = userAccountRepository.findAll().stream()
                .filter(u -> "GUEST".equals(u.getRole().getName()))
                .count();

        // Property statistics
        long totalProperties = propertyRepository.count();
        long activeProperties = propertyRepository.findAll().stream()
                .filter(p -> "ACTIVE".equals(p.getStatus().getName()))
                .count();

        // Booking statistics
        long totalBookings = bookingRepository.count();
        long pendingBookings = bookingRepository.findAll().stream()
                .filter(b -> "Pending".equals(b.getStatus().getName()))
                .count();
        long confirmedBookings = bookingRepository.findAll().stream()
                .filter(b -> "Confirmed".equals(b.getStatus().getName()))
                .count();
        long completedBookings = bookingRepository.findAll().stream()
                .filter(b -> "Completed".equals(b.getStatus().getName()))
                .count();

        // Revenue statistics
        BigDecimal totalRevenue = bookingRepository.findAll().stream()
                .filter(b -> "Completed".equals(b.getStatus().getName()))
                .map(Booking::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal monthlyRevenue = bookingRepository.findAll().stream()
                .filter(b -> "Completed".equals(b.getStatus().getName())
                        && b.getCreatedAt().getMonth() == LocalDate.now().getMonth()
                        && b.getCreatedAt().getYear() == LocalDate.now().getYear())
                .map(Booking::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Promotion statistics
        long totalPromotions = promotionRepository.count();
        long activePromotions = promotionRepository.findAll().stream()
                .filter(p -> "ACTIVE".equals(p.getStatus().getName()))
                .count();

        // Build response
        stats.put("users", Map.of(
                "total", totalUsers,
                "active", activeUsers,
                "hosts", hostsCount,
                "guests", guestsCount
        ));

        stats.put("properties", Map.of(
                "total", totalProperties,
                "active", activeProperties
        ));

        stats.put("bookings", Map.of(
                "total", totalBookings,
                "pending", pendingBookings,
                "confirmed", confirmedBookings,
                "completed", completedBookings
        ));

        stats.put("revenue", Map.of(
                "total", totalRevenue,
                "monthly", monthlyRevenue
        ));

        stats.put("promotions", Map.of(
                "total", totalPromotions,
                "active", activePromotions
        ));

        return stats;
    }

    @Override
    public Map<String, Object> getStatisticsByDateRange(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> stats = new HashMap<>();

        // Bookings in date range
        List<Booking> bookingsInRange = bookingRepository.findAll().stream()
                .filter(b -> !b.getCreatedAt().toLocalDate().isBefore(startDate)
                        && !b.getCreatedAt().toLocalDate().isAfter(endDate))
                .collect(Collectors.toList());

        long totalBookings = bookingsInRange.size();
        BigDecimal totalRevenue = bookingsInRange.stream()
                .filter(b -> "Completed".equals(b.getStatus().getName()))
                .map(Booking::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // New users in date range
        long newUsers = userAccountRepository.findAll().stream()
                .filter(u -> u.getCreateDate() != null
                        && !u.getCreateDate().isBefore(startDate)
                        && !u.getCreateDate().isAfter(endDate))
                .count();

        stats.put("dateRange", Map.of("startDate", startDate, "endDate", endDate));
        stats.put("bookings", totalBookings);
        stats.put("revenue", totalRevenue);
        stats.put("newUsers", newUsers);

        return stats;
    }

    // ==================== User Management ====================

    @Override
    public Page<UserAccountDTO> getAllUsers(String keyword, String role, String status, Pageable pageable) {
        Page<UserAccount> users;

        if (role != null && !role.isEmpty()) {
            users = userAccountRepository.findAll(pageable);
            // Filter by role in memory (since repository doesn't have this method yet)
            List<UserAccount> filteredUsers = users.getContent().stream()
                    .filter(u -> role.equalsIgnoreCase(u.getRole().getName()))
                    .collect(Collectors.toList());
            return new org.springframework.data.domain.PageImpl<>(
                    filteredUsers.stream().map(UserAccountMapper::toDTO).collect(Collectors.toList()),
                    pageable,
                    filteredUsers.size()
            );
        } else {
            users = userAccountRepository.findAll(keyword, pageable);
        }

        return users.map(UserAccountMapper::toDTO);
    }

    @Override
    public UserAccountDTO getUserById(Integer userId) {
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new DataNotFoundException("User not found with id: " + userId));
        return UserAccountMapper.toDTO(user);
    }

    @Override
    @Transactional
    public UserAccountDTO updateUser(Integer userId, UpdateUserDTO updateUserDTO) {
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new DataNotFoundException("User not found with id: " + userId));

        // Update fields
        if (updateUserDTO.getFullName() != null) {
            user.setFullName(updateUserDTO.getFullName());
        }
        if (updateUserDTO.getPhoneNumber() != null) {
            user.setPhone(updateUserDTO.getPhoneNumber());
        }
        if (updateUserDTO.getAddress() != null) {
            user.setAddress(updateUserDTO.getAddress());
        }
        if (updateUserDTO.getDateOfBirth() != null) {
            // Convert Date to LocalDate
            java.time.LocalDate localDate = updateUserDTO.getDateOfBirth().toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();
            user.setDob(localDate);
        }

        UserAccount savedUser = userAccountRepository.save(user);
        return UserAccountMapper.toDTO(savedUser);
    }

    @Override
    @Transactional
    public UserAccountDTO changeUserRole(Integer userId, String roleName) {
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new DataNotFoundException("User not found with id: " + userId));

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new DataNotFoundException("Role not found: " + roleName));

        user.setRole(role);
        UserAccount savedUser = userAccountRepository.save(user);
        return UserAccountMapper.toDTO(savedUser);
    }

    @Override
    @Transactional
    public UserAccountDTO changeUserStatus(Integer userId, String statusName) {
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new DataNotFoundException("User not found with id: " + userId));

        Status status = statusRepository.findByName(statusName)
                .orElseThrow(() -> new DataNotFoundException("Status not found: " + statusName));

        user.setStatus(status);
        UserAccount savedUser = userAccountRepository.save(user);
        return UserAccountMapper.toDTO(savedUser);
    }

    @Override
    @Transactional
    public void deleteUser(Integer userId) {
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new DataNotFoundException("User not found with id: " + userId));

        // Soft delete - set status to DELETED
        Status deletedStatus = statusRepository.findByName("DELETED")
                .orElse(statusRepository.findByName("INACTIVE")
                        .orElseThrow(() -> new DataNotFoundException("Status not found")));

        user.setStatus(deletedStatus);
        userAccountRepository.save(user);
    }

    // ==================== Property Management ====================

    @Override
    public Page<PropertyDTO> getAllProperties(String keyword, String status, Pageable pageable) {
        Page<Property> properties = propertyRepository.findAll(pageable);
        return properties.map(PropertyMapper::toDTO);
    }

    @Override
    public PropertyDTO getPropertyById(Integer propertyId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new DataNotFoundException("Property not found with id: " + propertyId));
        return PropertyMapper.toDTO(property);
    }

    @Override
    @Transactional
    public PropertyDTO changePropertyStatus(Integer propertyId, String statusName) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new DataNotFoundException("Property not found with id: " + propertyId));

        Status status = statusRepository.findByName(statusName)
                .orElseThrow(() -> new DataNotFoundException("Status not found: " + statusName));

        property.setStatus(status);
        Property savedProperty = propertyRepository.save(property);
        return PropertyMapper.toDTO(savedProperty);
    }

    @Override
    @Transactional
    public void deleteProperty(Integer propertyId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new DataNotFoundException("Property not found with id: " + propertyId));

        // Soft delete - set status to DELETED
        Status deletedStatus = statusRepository.findByName("DELETED")
                .orElse(statusRepository.findByName("INACTIVE")
                        .orElseThrow(() -> new DataNotFoundException("Status not found")));

        property.setStatus(deletedStatus);
        propertyRepository.save(property);
    }

    // ==================== Booking Management ====================

    @Override
    public Page<BookingDTO> getAllBookings(String status, Pageable pageable) {
        Page<Booking> bookings = bookingRepository.findAll(pageable);
        return bookings.map(BookingMapper::toDTO);
    }

    @Override
    public BookingDTO getBookingById(Integer bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new DataNotFoundException("Booking not found with id: " + bookingId));
        return BookingMapper.toDTO(booking);
    }

    @Override
    @Transactional
    public BookingDTO changeBookingStatus(Integer bookingId, String statusName) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new DataNotFoundException("Booking not found with id: " + bookingId));

        Status status = statusRepository.findByName(statusName)
                .orElseThrow(() -> new DataNotFoundException("Status not found: " + statusName));

        booking.setStatus(status);
        Booking savedBooking = bookingRepository.save(booking);
        return BookingMapper.toDTO(savedBooking);
    }

    @Override
    @Transactional
    public void cancelBooking(Integer bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new DataNotFoundException("Booking not found with id: " + bookingId));

        Status cancelledStatus = statusRepository.findByName("Cancelled")
                .orElseThrow(() -> new DataNotFoundException("Status not found: Cancelled"));

        booking.setStatus(cancelledStatus);
        bookingRepository.save(booking);
    }

    // ==================== Promotion Management ====================

    @Override
    public Page<PromotionDTO> getAllPromotions(String status, Pageable pageable) {
        Page<Promotion> promotions = promotionRepository.findAll(pageable);
        return promotions.map(this::toPromotionDTO);
    }

    @Override
    public Page<UserPromotionManagementDTO> getUsersWithPromotionStats(Pageable pageable) {
        Page<UserAccount> users = userAccountRepository.findAllUsersForPromotionManagement(pageable);
        
        return users.map(user -> {
            // Get promotion count
            Long promotionsCount = userPromotionRepository.countPromotionsByUserId(user.getId());
            
            // Get bookings count
            Long bookingsCount = bookingRepository.countBookingsByUserId(user.getId());
            
            // Get total spent
            BigDecimal totalSpent = transactionRepository.getTotalSpentByUserId(user.getId());
            
            // Get current promotion codes
            List<String> promotionCodes = userPromotionRepository.findPromotionCodesByUserId(user.getId());
            
            return UserPromotionManagementDTO.builder()
                    .userId(user.getId())
                    .fullName(user.getFullName())
                    .email(user.getEmail())
                    .promotionsCount(promotionsCount != null ? promotionsCount.intValue() : 0)
                    .bookingsCount(bookingsCount != null ? bookingsCount.intValue() : 0)
                    .totalSpent(totalSpent != null ? totalSpent : BigDecimal.ZERO)
                    .status(user.getStatus().getName())
                    .currentPromotions(promotionCodes != null ? promotionCodes : new ArrayList<>())
                    .build();
        });
    }

    @Override
    @Transactional
    public com.Cybersoft.Final_Capstone.dto.AssignPromotionResponseDTO assignPromotionToUser(
            com.Cybersoft.Final_Capstone.payload.request.AdminAssignPromotionRequest request) {
        
        Integer userId = request.getUserId();
        String promotionCode = request.getPromotionCode();
        
        // 1. Check if user already has this promotion
        if (userPromotionRepository.existsByUserIdAndPromotionCode(userId, promotionCode)) {
            throw new RuntimeException("User already has this promotion code assigned: " + promotionCode);
        }
        
        // 2. Get user
        UserAccount user = userAccountRepository.findById(userId)
            .orElseThrow(() -> new DataNotFoundException("User not found with ID: " + userId));
        
        // 3. Validate user status
        if ("DELETED".equals(user.getStatus().getName())) {
            throw new RuntimeException("Cannot assign promotion to deleted user");
        }
        
        // 4. Get promotion by code
        Promotion promotion = promotionRepository.findByCode(promotionCode)
            .orElseThrow(() -> new DataNotFoundException("Promotion not found with code: " + promotionCode));
        
        // 5. Validate promotion status - Check both ID and name
        // Status ID = 2 means INACTIVE - cannot assign
        if (promotion.getStatus().getId() == 2) {
            throw new RuntimeException("Cannot assign INACTIVE promotion (status ID: 2). Promotion code: " + promotionCode);
        }
        
        // Also check by name for safety
        if ("INACTIVE".equals(promotion.getStatus().getName()) || "DELETED".equals(promotion.getStatus().getName())) {
            throw new RuntimeException("Cannot assign promotion with status: " + promotion.getStatus().getName());
        }
        
        // Status must be ACTIVE (ID = 1)
        if (promotion.getStatus().getId() != 1 && !"ACTIVE".equals(promotion.getStatus().getName())) {
            throw new RuntimeException("Promotion must be ACTIVE to assign. Current status: " + promotion.getStatus().getName() + " (ID: " + promotion.getStatus().getId() + ")");
        }
        
        // 6. Check if promotion end date is still valid (not expired)
        LocalDateTime now = LocalDateTime.now();
        if (promotion.getEndDate() != null) {
            if (promotion.getEndDate().isBefore(now)) {
                throw new RuntimeException("Cannot assign expired promotion. End date: " + promotion.getEndDate() + ", Current time: " + now);
            }
            // Also check if end date is today but already passed
            if (promotion.getEndDate().toLocalDate().isBefore(now.toLocalDate())) {
                throw new RuntimeException("Cannot assign promotion that ended on: " + promotion.getEndDate().toLocalDate());
            }
        }
        
        // 7. Create new user promotion
        UserPromotion userPromotion = new UserPromotion();
        userPromotion.setUserAccount(user);
        userPromotion.setPromotion(promotion);
        userPromotion.setAssignedAt(LocalDateTime.now());
        
        // Set expiration date
        if (promotion.getRemainingDays() != null && promotion.getRemainingDays() > 0) {
            userPromotion.setExpiresAt(LocalDateTime.now().plusDays(promotion.getRemainingDays()));
        } else if (promotion.getEndDate() != null) {
            userPromotion.setExpiresAt(promotion.getEndDate());
        }
        
        // Set status to ACTIVE
        Status activeStatus = statusRepository.findByName("ACTIVE")
            .orElseThrow(() -> new DataNotFoundException("Status ACTIVE not found"));
        userPromotion.setStatus(activeStatus);
        userPromotion.setIsLocked(false);
        
        // 8. Save
        UserPromotion savedUserPromotion = userPromotionRepository.save(userPromotion);
        
        // 9. Build response
        return com.Cybersoft.Final_Capstone.dto.AssignPromotionResponseDTO.builder()
                .userPromotionId(savedUserPromotion.getId())
                .userId(user.getId())
                .userFullName(user.getFullName())
                .userEmail(user.getEmail())
                .promotionId(promotion.getId())
                .promotionCode(promotion.getCode())
                .promotionName(promotion.getName())
                .assignedAt(savedUserPromotion.getAssignedAt())
                .expiresAt(savedUserPromotion.getExpiresAt())
                .status(savedUserPromotion.getStatus().getName())
                .build();
    }
    
    @Override
    @Transactional
    public void removePromotionFromUser(Integer userId, String promotionCode) {
        // 1. Check if user has this promotion
        UserPromotion userPromotion = userPromotionRepository
            .findByUserAccountAndPromotionCode(userId, promotionCode)
            .orElseThrow(() -> new RuntimeException(
                "User does not have this promotion assigned. UserId: " + userId + ", PromotionCode: " + promotionCode
            ));
        
        // 2. Check if promotion has been used (has usage records)
        if (userPromotion.getUsages() != null && !userPromotion.getUsages().isEmpty()) {
            throw new RuntimeException("Cannot remove promotion that has already been used by the user");
        }
        
        // 3. Delete the user promotion
        userPromotionRepository.delete(userPromotion);
    }

    // Host Management

    @Override
    public Page<com.Cybersoft.Final_Capstone.dto.HostManagementDTO> getHostsWithStatistics(Pageable pageable) {
        Page<UserAccount> hosts = userAccountRepository.findAllHostsForManagement(pageable);
        
        return hosts.map(host -> {
            // Get properties count
            Long propertiesCount = propertyRepository.countByHostId(host.getId());
            
            // Get total bookings count for all host's properties
            Long totalBookings = bookingRepository.countBookingsByHostId(host.getId());
            
            // Get total revenue from all successful transactions of host's bookings
            BigDecimal totalRevenue = transactionRepository.getTotalRevenueByHostId(host.getId());
            
            return com.Cybersoft.Final_Capstone.dto.HostManagementDTO.builder()
                    .hostId(host.getId())
                    .fullName(host.getFullName())
                    .email(host.getEmail())
                    .phone(host.getPhone())
                    .joinedDate(host.getCreateDate())
                    .propertiesCount(propertiesCount != null ? propertiesCount.intValue() : 0)
                    .totalBookings(totalBookings != null ? totalBookings.intValue() : 0)
                    .totalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO)
                    .status(host.getStatus().getName())
                    .build();
        });
    }

    @Override
    @Transactional
    public void suspendHostAccount(Integer hostId) {
        // 1. Get host account
        UserAccount host = userAccountRepository.findById(hostId)
            .orElseThrow(() -> new DataNotFoundException("Host not found with ID: " + hostId));
        
        // 2. Verify user is a host
        if (!"HOST".equalsIgnoreCase(host.getRole().getName())) {
            throw new RuntimeException("User is not a HOST. User ID: " + hostId + ", Role: " + host.getRole().getName());
        }
        
        // 3. Check if already suspended
        if (host.getStatus().getId() == 2) {
            throw new RuntimeException("Host account is already suspended");
        }
        
        // 4. Get INACTIVE status (ID = 2)
        Status inactiveStatus = statusRepository.findById(2)
            .orElseThrow(() -> new DataNotFoundException("Status INACTIVE not found"));
        
        // 5. Suspend host account
        host.setStatus(inactiveStatus);
        userAccountRepository.save(host);
        
        // 6. Set all properties of this host to UNAVAILABLE (ID = 5)
        List<Property> hostProperties = propertyRepository.findByHostId(hostId);
        if (hostProperties != null && !hostProperties.isEmpty()) {
            // Get UNAVAILABLE status (ID = 5) for properties
            Status unavailableStatus = statusRepository.findById(5)
                .orElseThrow(() -> new DataNotFoundException("Status UNAVAILABLE not found"));
            
            for (Property property : hostProperties) {
                property.setStatus(unavailableStatus);
            }
            propertyRepository.saveAll(hostProperties);
        }
    }

    @Override
    @Transactional
    public void unsuspendHostAccount(Integer hostId) {
        // 1. Get host account
        UserAccount host = userAccountRepository.findById(hostId)
            .orElseThrow(() -> new DataNotFoundException("Host not found with ID: " + hostId));
        
        // 2. Verify user is a host
        if (!"HOST".equalsIgnoreCase(host.getRole().getName())) {
            throw new RuntimeException("User is not a HOST. User ID: " + hostId + ", Role: " + host.getRole().getName());
        }
        
        // 3. Check if already active
        if (host.getStatus().getId() == 1) {
            throw new RuntimeException("Host account is already active");
        }
        
        // 4. Get ACTIVE status (ID = 1)
        Status activeStatus = statusRepository.findById(1)
            .orElseThrow(() -> new DataNotFoundException("Status ACTIVE not found"));
        
        // 5. Activate host account
        host.setStatus(activeStatus);
        userAccountRepository.save(host);
        
        // 6. Set all properties of this host to AVAILABLE (ID = 4)
        List<Property> hostProperties = propertyRepository.findByHostId(hostId);
        if (hostProperties != null && !hostProperties.isEmpty()) {
            // Get AVAILABLE status (ID = 4) for properties
            Status availableStatus = statusRepository.findById(4)
                .orElseThrow(() -> new DataNotFoundException("Status AVAILABLE not found"));
            
            for (Property property : hostProperties) {
                property.setStatus(availableStatus);
            }
            propertyRepository.saveAll(hostProperties);
        }
    }

    // ==================== Review Management ====================

    @Override
    public Page<ReviewDTO> getAllReviews(Integer propertyId, Pageable pageable) {
        Page<UserReview> reviews;
        if (propertyId != null) {
            // Filter by propertyId
            reviews = userReviewRepository.findAll(pageable);
            List<UserReview> filteredReviews = reviews.getContent().stream()
                    .filter(review -> review.getProperty().getId().equals(propertyId))
                    .collect(Collectors.toList());
            return new org.springframework.data.domain.PageImpl<>(
                    filteredReviews.stream().map(this::toReviewDTO).collect(Collectors.toList()),
                    pageable,
                    filteredReviews.size()
            );
        } else {
            reviews = userReviewRepository.findAll(pageable);
        }
        return reviews.map(this::toReviewDTO);
    }

    @Override
    @Transactional
    public void deleteReview(Integer reviewId) {
        UserReview review = userReviewRepository.findById(reviewId)
                .orElseThrow(() -> new DataNotFoundException("Review not found with id: " + reviewId));
        userReviewRepository.delete(review);
    }

    // ==================== Reports & Analytics ====================

    @Override
    public Map<String, Object> getRevenueReport(LocalDate startDate, LocalDate endDate, String groupBy) {
        Map<String, Object> report = new HashMap<>();

        List<Booking> bookings = bookingRepository.findAll().stream()
                .filter(b -> "Completed".equals(b.getStatus().getName())
                        && !b.getCreatedAt().toLocalDate().isBefore(startDate)
                        && !b.getCreatedAt().toLocalDate().isAfter(endDate))
                .collect(Collectors.toList());

        BigDecimal totalRevenue = bookings.stream()
                .map(Booking::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        report.put("startDate", startDate);
        report.put("endDate", endDate);
        report.put("totalRevenue", totalRevenue);
        report.put("totalBookings", bookings.size());
        report.put("averageBookingValue", bookings.isEmpty() ? BigDecimal.ZERO
                : totalRevenue.divide(BigDecimal.valueOf(bookings.size()), 2, java.math.RoundingMode.HALF_UP));

        return report;
    }

    @Override
    public List<HostStatisticsDTO> getTopHosts(String sortBy, int limit) {
        List<UserAccount> hosts = userAccountRepository.findAll().stream()
                .filter(u -> "HOST".equals(u.getRole().getName()))
                .limit(limit)
                .collect(Collectors.toList());

        // Create statistics for each host
        return hosts.stream()
                .map(host -> {
                    HostStatisticsDTO stats = new HostStatisticsDTO();
                    stats.setHostId(host.getId());
                    stats.setHostName(host.getFullName());
                    stats.setTotalProperties(host.getHostedProperties().size());
                    // Add more statistics as needed
                    return stats;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<PropertyDTO> getTopProperties(String sortBy, int limit) {
        List<Property> properties = propertyRepository.findAll().stream()
                .limit(limit)
                .collect(Collectors.toList());
        return properties.stream()
                .map(PropertyMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getUserActivityReport(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> report = new HashMap<>();

        long newUsers = userAccountRepository.findAll().stream()
                .filter(u -> u.getCreateDate() != null
                        && !u.getCreateDate().isBefore(startDate)
                        && !u.getCreateDate().isAfter(endDate))
                .count();

        report.put("startDate", startDate);
        report.put("endDate", endDate);
        report.put("newUsers", newUsers);

        return report;
    }

    // ==================== Helper Methods ====================

    private PromotionDTO toPromotionDTO(Promotion promotion) {
        PromotionDTO dto = new PromotionDTO();
        dto.setId(promotion.getId());
        dto.setCode(promotion.getCode());
        dto.setName(promotion.getName());
        dto.setDescription(promotion.getDescription());
        dto.setDiscountValue(promotion.getDiscountValue() != null ? promotion.getDiscountValue().toString() : "0");
        dto.setDiscountType(promotion.getDiscountType() != null ? promotion.getDiscountType().name() : "");

        // Map dates
        dto.setStartDate(promotion.getStartDate());
        dto.setEndDate(promotion.getEndDate());

        // Map usage limits
        dto.setUsageLimit(promotion.getUsageLimit() != null ? promotion.getUsageLimit() : -1);
        dto.setTimesUsed(promotion.getTimesUsed() != null ? promotion.getTimesUsed() : 0);

        // Map timestamps
        dto.setCreatedAt(promotion.getCreatedAt());
        dto.setUpdatedAt(promotion.getUpdatedAt());

        // Map active status
        dto.setActive("ACTIVE".equals(promotion.getStatus().getName()));

        // Map user promotions (empty list if null)
        List<UserPromotionDTO> userPromotionList = promotion.getUserPromotions() != null
            ? promotion.getUserPromotions().stream().map(up -> {
                com.Cybersoft.Final_Capstone.dto.UserPromotionDTO upDto = new com.Cybersoft.Final_Capstone.dto.UserPromotionDTO();
                upDto.setId(up.getId());
                upDto.setUserId(up.getUserAccount().getId());
                upDto.setUserName(up.getUserAccount().getFullName());
                upDto.setPromotionCode(promotion.getCode());
                upDto.setPromotionName(promotion.getName());
                upDto.setAssignedDate(up.getAssignedAt());
                upDto.setExpiresDate(up.getExpiresAt());
                upDto.setActive("ACTIVE".equals(up.getStatus().getName()));
                return upDto;
            }).toList()
            : java.util.Collections.emptyList();

        dto.setUserPromotions(userPromotionList);

        // Đếm số lượng người dùng đã được gán promotion
        dto.setTotalAssignedUsers(userPromotionList.size());

        return dto;
    }

    private ReviewDTO toReviewDTO(UserReview review) {
        ReviewDTO dto = new ReviewDTO();
        dto.setReviewId(review.getId());
        dto.setRating(review.getRating());
        dto.setComment(review.getComment());
        dto.setPropertyId(review.getProperty().getId());
        dto.setReviewDate(review.getReviewDate());
        return dto;
    }
}

