package dev.mercadolab.store.dto.response;

import java.math.BigDecimal;

public record AuthResponse (
    String firstName,
    String role,
    String token,
    BigDecimal credit
) {}

