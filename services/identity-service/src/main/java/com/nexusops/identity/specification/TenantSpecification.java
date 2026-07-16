package com.nexusops.identity.specification;

import com.nexusops.identity.entity.Tenant;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.Locale;

public final class TenantSpecification {

    private TenantSpecification() {
    }

    public static Specification<Tenant> withFilters(
            String search,
            Boolean active
    ) {
        return Specification.allOf(
                containsSearchText(search),
                hasActiveStatus(active)
        );
    }

    private static Specification<Tenant> containsSearchText(String search) {

        if (!StringUtils.hasText(search)) {
            return Specification.unrestricted();
        }

        String searchPattern =
                "%" + search.trim().toLowerCase(Locale.ROOT) + "%";

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.or(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("name")),
                                searchPattern
                        ),
                        criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("code")),
                                searchPattern
                        )
                );
    }

    private static Specification<Tenant> hasActiveStatus(Boolean active) {

        if (active == null) {
            return Specification.unrestricted();
        }

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("active"), active);
    }
}