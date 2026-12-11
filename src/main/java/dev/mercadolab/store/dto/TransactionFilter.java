package dev.mercadolab.store.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

public record TransactionFilter(

        @Pattern(regexp = "debit|credit|refund")
        String type,

        @Positive
        Long sellerId,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        @Size(max = 2, message = "You can provide at most 2 dates")
        List<LocalDate> dates
) {
    public boolean isEmpty() {
        return this.type == null
                && this.sellerId == null
                && (this.dates == null || this.dates.isEmpty());
    }
}
