package dev.mercadolab.store.domain.specification;

import dev.mercadolab.store.domain.model.Beneficiary;
import dev.mercadolab.store.domain.model.User;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

public class UserSpecifications {

    public static Specification<User> hasRole(String role) {
        return (root, query, cb) -> cb.equal(root.get("role"), role);
    }

    public static Specification<User> isEnabled() {
        return (root, query, cb) -> cb.isTrue(root.get("isEnabled"));
    }

    public static Specification<User> activationTokenIsNull() {
        return (root, query, cb) -> cb.isNull(root.get("activationToken"));
    }

    public static Specification<User> nameContains(String name) {
        return (root, query, cb) -> {
            String likePattern = "%" + name.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("firstName")), likePattern),
                    cb.like(cb.lower(root.get("lastName")), likePattern),
                    cb.like(cb.lower(root.get("email")), likePattern),
                    cb.like(cb.lower(root.get("ci")), likePattern)
            );
        };
    }

    public static Specification<User> beneficiaryCiContains(String name) {
        return (root, query, cb) -> {
            String likePattern = "%" + name.toLowerCase() + "%";

            Join<User, Beneficiary> beneficiaries = root.join("beneficiaries", JoinType.LEFT);
            return cb.like(cb.lower(beneficiaries.get("ci")), likePattern);
        };
    }
}

