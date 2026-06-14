package com.onushiddhanto.specification;

import com.onushiddhanto.entity.Problem;
import com.onushiddhanto.enums.Category;
import com.onushiddhanto.enums.Difficulty;
import com.onushiddhanto.enums.ProblemStatus;
import com.onushiddhanto.enums.ProblemType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ProblemSpecification {

    private ProblemSpecification() {}

    public static Specification<Problem> withFilters(
            Category category,
            Difficulty difficulty,
            ProblemType problemType,
            ProblemStatus status,
            boolean activeOnly
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (difficulty != null) {
                predicates.add(cb.equal(root.get("difficulty"), difficulty));
            }
            if (problemType != null) {
                predicates.add(cb.equal(root.get("problemType"), problemType));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (activeOnly) {
                predicates.add(cb.equal(root.get("active"), true));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
