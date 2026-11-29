package com.example.backend.repositories.specifications;

import com.example.backend.models.BrewingEquipment;
import com.example.backend.models.EquipmentStatus;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;
import java.util.UUID;

/** Optional filters for the brew methods list. A null/blank filter matches everything. */
public final class BrewingEquipmentSpecifications {

    private static final char ESCAPE_CHAR = '\\';

    private BrewingEquipmentSpecifications() {
    }

    public static Specification<BrewingEquipment> belongsTo(UUID userId) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("userId"), userId);
    }

    public static Specification<BrewingEquipment> hasStatus(EquipmentStatus status) {
        return (root, query, criteriaBuilder) -> status == null
                ? criteriaBuilder.conjunction()
                : criteriaBuilder.equal(root.get("status"), status);
    }

    /** Case-insensitive search in name, brand, model and purchase origin. */
    public static Specification<BrewingEquipment> matchesSearch(String search) {
        return (root, query, criteriaBuilder) -> {
            if (search == null || search.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            String pattern = "%" + escapeLikeWildcards(search.trim().toLowerCase(Locale.ROOT)) + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), pattern, ESCAPE_CHAR),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("brand")), pattern, ESCAPE_CHAR),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("model")), pattern, ESCAPE_CHAR),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("purchaseOrigin")), pattern, ESCAPE_CHAR));
        };
    }

    /** "%" and "_" typed by the user are searched literally, not as wildcards. */
    private static String escapeLikeWildcards(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
