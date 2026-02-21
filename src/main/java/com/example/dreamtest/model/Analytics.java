package com.example.dreamtest.model;


import com.example.dreamtest.model.enums.*;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "analytics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Analytics {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "event_id")
    private UUID eventId;

    @Column(name = "merchant_id" , length = 20)
    private String merchantId;

    @Column(name = "event_timestamp")
    private LocalDateTime eventTimestamp;

    @Column( length = 50)
    @Enumerated(EnumType.STRING)
    private Product product;

    @Column(name = "event_type",  length = 100)
    @Enumerated(EnumType.STRING)
    private EventType eventType;

    @Column()
    private BigDecimal amount;

    @Column( length = 20)
    @Enumerated(EnumType.STRING)
    private EventStatus status;

    @Column( length = 20)
    @Enumerated(EnumType.STRING)
    private Channel channel;

    @Column(length = 100)
    private String region;

    @Column(name = "merchant_tier", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private MerchantTier merchantTier;

    @PrePersist
    @PreUpdate
    private void validateEventType() {
        if (product != null && eventType != null && !eventType.isValidFor(product)) {
            throw new IllegalStateException(
                    "EventType " + eventType + " is not valid for Product " + product
            );
        }
    }


}
