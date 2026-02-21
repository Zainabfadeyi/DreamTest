package com.example.dreamtest.service;
//
import com.example.dreamtest.model.enums.EventStatus;
import com.example.dreamtest.model.enums.EventType;
import com.example.dreamtest.model.enums.Product;
import com.example.dreamtest.repository.AnalyticsRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//import java.math.BigDecimal;
//import java.util.*;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//public class AnalyticsService {
//
//    private final AnalyticsRepository repository;
//
//    public Map<String, Object> getTopMerchant() {
//        Object result = repository.findTopMerchant();
//        Object[] row = (Object[]) result;
//        Map<String, Object> response = new HashMap<>();
//        response.put("merchant_id", row[0]);
//        response.put("total_volume", row[1]);
//        return response;
//    }
//
//    public Map<String, Long> getMonthlyActiveMerchants() {
//        List<Object[]> results = repository.findMonthlyActiveMerchants();
//        // LinkedHashMap preserves the chronological order
//        return results.stream().collect(Collectors.toMap(
//                row -> row[0].toString(),
//                row -> (Long) row[1],
//                (v1, v2) -> v1,
//                LinkedHashMap::new
//        ));
//    }
//
//    public Map<String, Long> getProductAdoption() {
//        List<Object[]> results = repository.findProductAdoption();
//        return results.stream().collect(Collectors.toMap(
//                row -> row[0].toString(),
//                row -> (Long) row[1],
//                (v1, v2) -> v1,
//                LinkedHashMap::new
//        ));
//    }
//
//public Map<String, Long> getKycFunnel() {
//    // Define exactly what types we want to look for
//    List<EventType> kycTypes = List.of(
//            EventType.DOCUMENT_SUBMITTED,
//            EventType.VERIFICATION_COMPLETED,
//            EventType.TIER_UPGRADE
//    );
//
//    List<Object[]> results = repository.findKycFunnelData(EventStatus.SUCCESS, kycTypes);
//
//    Map<String, Long> funnel = new LinkedHashMap<>();
//    funnel.put("documents_submitted", 0L);
//    funnel.put("verifications_completed", 0L);
//    funnel.put("tier_upgrades", 0L);
//
//    for (Object[] row : results) {
//        EventType type = (EventType) row[0];
//        Long count = (Long) row[1];
//
//        if (type == EventType.DOCUMENT_SUBMITTED) funnel.put("documents_submitted", count);
//        else if (type == EventType.VERIFICATION_COMPLETED) funnel.put("verifications_completed", count);
//        else if (type == EventType.TIER_UPGRADE) funnel.put("tier_upgrades", count);
//    }
//    return funnel;
//}
//
//
//    public List<Map<String, Object>> getFailureRates() {
//        List<EventStatus> statuses = List.of(EventStatus.SUCCESS, EventStatus.FAILED);
//        List<Object[]> results = repository.findStatusCountsPerProduct(statuses);
//
//        // Grouping data by Product: Product -> Status -> Count
//        Map<Product, Map<EventStatus, Long>> statsMap = new HashMap<>();
//
//        for (Object[] row : results) {
//            Product prod = (Product) row[0];
//            EventStatus status = (EventStatus) row[1];
//            Long count = (Long) row[2];
//
//            statsMap.computeIfAbsent(prod, k -> new HashMap<>()).put(status, count);
//        }
//
//        return statsMap.entrySet().stream()
//                .map(entry -> {
//                    long success = entry.getValue().getOrDefault(EventStatus.SUCCESS, 0L);
//                    long failed = entry.getValue().getOrDefault(EventStatus.FAILED, 0L);
//                    long total = success + failed;
//
//                    double rate = (total == 0) ? 0.0 : ((double) failed / total) * 100;
//
//                    Map<String, Object> response = new HashMap<>();
//                    response.put("product", entry.getKey());
//                    response.put("failure_rate", Math.round(rate * 10.0) / 10.0); // 1 decimal place
//                    return response;
//                })
//                // Sort by failure_rate descending
//                .sorted((a, b) -> Double.compare((Double) b.get("failure_rate"), (Double) a.get("failure_rate")))
//                .collect(Collectors.toList());
//    }
//}
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final AnalyticsRepository repository;

    public Map<String, Object> getTopMerchant() {
        Object result = repository.findTopMerchant();
        Map<String, Object> response = new HashMap<>();

        // If dataset is empty, result will be null
        if (result == null) {
            response.put("merchant_id", "N/A");
            response.put("total_volume", 0.00);
            return response;
        }

        Object[] row = (Object[]) result;
        response.put("merchant_id", row[0] != null ? row[0] : "UNKNOWN");

        // FORMATTING: Ensure 2 decimal places for monetary values
        BigDecimal volume = row[1] != null ? new BigDecimal(row[1].toString()) : BigDecimal.ZERO;
        response.put("total_volume", volume.setScale(2, RoundingMode.HALF_UP));

        return response;
    }

    public Map<String, Long> getMonthlyActiveMerchants() {
        List<Object[]> results = repository.findMonthlyActiveMerchants();
        if (results == null || results.isEmpty()) return new LinkedHashMap<>();

        return results.stream()
                .filter(row -> row[0] != null) // Avoid null month keys
                .collect(Collectors.toMap(
                        row -> row[0].toString(),
                        row -> row[1] != null ? ((Number) row[1]).longValue() : 0L,
                        (v1, v2) -> v1,
                        LinkedHashMap::new
                ));
    }

    public Map<String, Long> getProductAdoption() {
        List<Object[]> results = repository.findProductAdoption();
        if (results == null || results.isEmpty()) return new LinkedHashMap<>();

        return results.stream()
                .filter(row -> row[0] != null)
                .collect(Collectors.toMap(
                        row -> row[0].toString(),
                        row -> row[1] != null ? ((Number) row[1]).longValue() : 0L,
                        (v1, v2) -> v1,
                        LinkedHashMap::new
                ));
    }

    public Map<String, Long> getKycFunnel() {
        List<EventType> kycTypes = List.of(
                EventType.DOCUMENT_SUBMITTED,
                EventType.VERIFICATION_COMPLETED,
                EventType.TIER_UPGRADE
        );

        // Ensure defaults are always present even if DB returns nothing
        Map<String, Long> funnel = new LinkedHashMap<>();
        funnel.put("documents_submitted", 0L);
        funnel.put("verifications_completed", 0L);
        funnel.put("tier_upgrades", 0L);

        List<Object[]> results = repository.findKycFunnelData(EventStatus.SUCCESS, kycTypes);
        if (results == null) return funnel;

        for (Object[] row : results) {
            if (row[0] == null) continue;
            EventType type = (EventType) row[0];
            Long count = row[1] != null ? ((Number) row[1]).longValue() : 0L;

            if (type == EventType.DOCUMENT_SUBMITTED) funnel.put("documents_submitted", count);
            else if (type == EventType.VERIFICATION_COMPLETED) funnel.put("verifications_completed", count);
            else if (type == EventType.TIER_UPGRADE) funnel.put("tier_upgrades", count);
        }
        return funnel;
    }

    public List<Map<String, Object>> getFailureRates() {
        List<EventStatus> statuses = List.of(EventStatus.SUCCESS, EventStatus.FAILED);
        List<Object[]> results = repository.findStatusCountsPerProduct(statuses);

        Map<Product, Map<EventStatus, Long>> statsMap = new HashMap<>();
        if (results == null) return new ArrayList<>();

        for (Object[] row : results) {
            if (row[0] == null || row[1] == null) continue;
            Product prod = (Product) row[0];
            EventStatus status = (EventStatus) row[1];
            Long count = row[2] != null ? ((Number) row[2]).longValue() : 0L;

            statsMap.computeIfAbsent(prod, k -> new HashMap<>()).put(status, count);
        }

        return statsMap.entrySet().stream()
                .map(entry -> {
                    long success = entry.getValue().getOrDefault(EventStatus.SUCCESS, 0L);
                    long failed = entry.getValue().getOrDefault(EventStatus.FAILED, 0L);
                    long total = success + failed;

                    // FORMATTING: Percentage to 1 decimal place
                    double rate = (total == 0) ? 0.0 : ((double) failed / total) * 100;
                    double formattedRate = Math.round(rate * 10.0) / 10.0;

                    Map<String, Object> response = new LinkedHashMap<>();
                    response.put("product", entry.getKey().toString());
                    response.put("failure_rate", formattedRate);
                    return response;
                })
                .sorted((a, b) -> Double.compare((Double) b.get("failure_rate"), (Double) a.get("failure_rate")))
                .collect(Collectors.toList());
    }
}