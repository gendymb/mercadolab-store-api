package dev.mercadolab.store.domain.model;

import lombok.*;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum UserRole {
    ADMIN("admin"),
    BUYER("buyer"),
    SELLER("seller"),
    MANAGER("manager");

    private final String value;

    public static boolean isValid(String value) {
        return Arrays.stream(values())
                .anyMatch(role -> role.value.equals(value));
    }

    public static String toView(String value) {
        if (UserRole.ADMIN.getValue().equals(value)){
            return "Administrador";
        } else if (UserRole.SELLER.getValue().equals(value)) {
            return "Vendedor";
        } else if (UserRole.BUYER.getValue().equals(value)) {
            return "Comprador";
        } else if (UserRole.MANAGER.getValue().equals(value)) {
            return "Manager";
        } else {
            return null;
        }
    }
}

