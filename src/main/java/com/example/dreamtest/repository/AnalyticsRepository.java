package com.example.dreamtest.repository;

import com.example.dreamtest.model.Analytics;
import com.example.dreamtest.model.enums.EventStatus;
import com.example.dreamtest.model.enums.EventType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface AnalyticsRepository extends JpaRepository<Analytics, UUID> {

    // 1. Top Merchant
    @Query("SELECT a.merchantId as merchantId, SUM(a.amount) as totalVolume " +
            "FROM Analytics a WHERE a.status = 'SUCCESS' " +
            "GROUP BY a.merchantId ORDER BY SUM(a.amount) DESC LIMIT 1")
    Object findTopMerchant();

    // 2. Monthly Active Merchants
    // We use a native query here because extracting Year-Month is easier in Postgres SQL
    @Query(value = "SELECT TO_CHAR(event_timestamp, 'YYYY-MM') as month, COUNT(DISTINCT merchant_id) as count " +
            "FROM analytics WHERE status = 'SUCCESS' " +
            "GROUP BY month ORDER BY month", nativeQuery = true)
    List<Object[]> findMonthlyActiveMerchants();

    // 3. Product Adoption
    @Query("SELECT a.product, COUNT(DISTINCT a.merchantId) as merchantCount " +
            "FROM Analytics a " +
            "GROUP BY a.product ORDER BY merchantCount DESC")
    List<Object[]> findProductAdoption();



        // Filter by your specific KYC Enum constants
//        @Query("SELECT a.eventType, COUNT(DISTINCT a.merchantId) FROM Analytics a " +
//                "WHERE a.status = com.example.dreamtest.model.EventStatus.SUCCESS " +
//                "AND a.eventType IN ( " +
//                "com.example.dreamtest.model.EventType.DOCUMENT_SUBMITTED, " +
//                "com.example.dreamtest.model.EventType.VERIFICATION_COMPLETED, " +
//                "com.example.dreamtest.model.EventType.TIER_UPGRADE) " +
//                "GROUP BY a.eventType")
//        List<Object[]> findKycFunnelData();
//
//        // Get counts for SUCCESS and FAILED status only
//        @Query("SELECT a.product, a.status, COUNT(a) FROM Analytics a " +
//                "WHERE a.status IN (com.example.dreamtest.model.EventStatus.SUCCESS, com.example.dreamtest.model.EventStatus.FAILED) " +
//                "GROUP BY a.product, a.status")
//        List<Object[]> findStatusCountsPerProduct();

    // 1. KYC Funnel using parameter binding
    @Query("SELECT a.eventType, COUNT(DISTINCT a.merchantId) FROM Analytics a " +
            "WHERE a.status = :status " +
            "AND a.eventType IN :types " +
            "GROUP BY a.eventType")
    List<Object[]> findKycFunnelData(
            @Param("status") EventStatus status,
            @Param("types") Collection<EventType> types
    );

    // 2. Failure Rates using parameter binding
    @Query("SELECT a.product, a.status, COUNT(a) FROM Analytics a " +
            "WHERE a.status IN :statuses " +
            "GROUP BY a.product, a.status")
    List<Object[]> findStatusCountsPerProduct(
            @Param("statuses") Collection<EventStatus> statuses
    );

}