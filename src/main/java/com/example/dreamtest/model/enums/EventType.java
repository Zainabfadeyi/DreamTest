package com.example.dreamtest.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Getter

public enum EventType {
    // POS
    CARD_TRANSACTION(Product.POS),
    CASH_WITHDRAWAL(Product.POS),
    TRANSFER(Product.POS),

    // AIRTIME
    AIRTIME_PURCHASE(Product.AIRTIME),
    DATA_PURCHASE(Product.AIRTIME),

    // BILLS
    ELECTRICITY(Product.BILLS),
    CABLE_TV(Product.BILLS),
    INTERNET(Product.BILLS),
    WATER(Product.BILLS),
    BETTING(Product.BILLS),

    // CARD_PAYMENT
    SUPPLIER_PAYMENT(Product.CARD_PAYMENT),
    INVOICE_PAYMENT(Product.CARD_PAYMENT),

    // SAVINGS
    DEPOSIT(Product.SAVINGS),
    WITHDRAWAL(Product.SAVINGS),
    INTEREST_CREDIT(Product.SAVINGS),
    AUTO_SAVE(Product.SAVINGS),

    // MONIEBOOK
    SALE_RECORDED(Product.MONIEBOOK),
    INVENTORY_UPDATE(Product.MONIEBOOK),
    EXPENSE_LOGGED(Product.MONIEBOOK),

    // KYC
    DOCUMENT_SUBMITTED(Product.KYC),
    VERIFICATION_COMPLETED(Product.KYC),
    TIER_UPGRADE(Product.KYC);

    private final Product product;

    // Manual constructor — Lombok @RequiredArgsConstructor doesn't work on enums
    EventType(Product product) {
        this.product = product;
    }

    public Product getProduct() {
        return product;
    }

    public boolean isValidFor(Product product) {
        return this.product == product;
    }

    public static Set<EventType> forProduct(Product product) {
        return Arrays.stream(values())
                .filter(e -> e.product == product)
                .collect(Collectors.toSet());
    }
}

