package dev.mercadolab.store.domain.specification;

import dev.mercadolab.store.domain.model.Transaction;
import dev.mercadolab.store.domain.model.User;
import jakarta.persistence.criteria.Path;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

public class TransactionSpecifications {

    public static Specification<Transaction> typeOf(String type) {
        return (root, query, cb) -> cb.like(root.get("transactionType"), type);
    }


    public static Specification<Transaction> bySeller(User seller) {
        return (root, query, cb) -> cb.equal(root.get("seller"), seller);
    }

    public static Specification<Transaction> toBuyer(User buyer) {
        return (root, query, cb) -> cb.equal(root.get("user"), buyer);
    }

    public static Specification<Transaction> betweenDates(List<LocalDate> dates) {
        return (root, query, cb) -> {
            if (dates == null || dates.isEmpty()) return cb.conjunction();

            Path<OffsetDateTime> timestampPath = root.get("timestamp");

            if (dates.size() == 1) {
                LocalDate date = dates.get(0);
                OffsetDateTime startOfDay = date.atStartOfDay().atOffset(ZoneOffset.UTC);
                OffsetDateTime endOfDay = date.atTime(LocalTime.MAX).atOffset(ZoneOffset.UTC);
                return cb.between(timestampPath, startOfDay, endOfDay);
            } else if (dates.size() == 2) {
                LocalDate startDate = dates.get(0).isBefore(dates.get(1)) ? dates.get(0) : dates.get(1);
                LocalDate endDate = dates.get(0).isAfter(dates.get(1)) ? dates.get(0) : dates.get(1);

                OffsetDateTime startOfRange = startDate.atStartOfDay().atOffset(ZoneOffset.UTC);
                OffsetDateTime endOfRange = endDate.atTime(LocalTime.MAX).atOffset(ZoneOffset.UTC);
                return cb.between(timestampPath, startOfRange, endOfRange);
            }

            return cb.conjunction();
        };
    }

}

