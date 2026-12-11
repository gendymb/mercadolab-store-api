package dev.mercadolab.store.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum TransactionType {
    CREDIT("credit"),
    DEBIT("debit"),
    REFUND("refund");

    private final String value;

    public static boolean isValid(String value) {
        return Arrays.stream(values())
                .anyMatch(type -> type.value.equals(value));
    }
}

