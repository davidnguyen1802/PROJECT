package com.Cybersoft.Final_Capstone.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.Cybersoft.Final_Capstone.Entity.Transaction;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Find transaction by order ID
    Optional<Transaction> findByOrderId(String orderId);

    // Find transaction by request ID
    Optional<Transaction> findByRequestId(String requestId);

    // Find transactions by booking ID
    List<Transaction> findByBookingId(Integer bookingId);

    // Find transactions by user ID
    List<Transaction> findByUserId(Integer userId);

    // Find transactions by payment status
    List<Transaction> findByPaymentStatus(String paymentStatus);

    // Find transactions by user and payment status
    List<Transaction> findByUserIdAndPaymentStatus(Integer userId, String paymentStatus);

    // Find transaction by booking ID and payment status
    Transaction findByBookingIdAndPaymentStatus(Integer bookingId, String paymentStatus);
    
    /**
     * Calculate total spent amount by user (only SUCCESS transactions)
     * Query directly from user_id column in transaction table
     */
    @Query(value = "SELECT COALESCE(SUM(total_amount), 0) FROM transaction " +
            "WHERE user_id = :userId AND payment_status = 'SUCCESS'",
            nativeQuery = true)
    java.math.BigDecimal getTotalSpentByUserId(@Param("userId") Integer userId);
    
    /**
     * Calculate total revenue for all properties of a host (only SUCCESS transactions)
     * Joins transaction -> booking -> property to filter by host
     */
    @Query(value = "SELECT COALESCE(SUM(t.total_amount), 0) FROM transaction t " +
            "JOIN booking b ON t.booking_id = b.id " +
            "JOIN property p ON b.property_id = p.id " +
            "WHERE p.host_id = :hostId AND t.payment_status = 'SUCCESS'",
            nativeQuery = true)
    java.math.BigDecimal getTotalRevenueByHostId(@Param("hostId") Integer hostId);
}
