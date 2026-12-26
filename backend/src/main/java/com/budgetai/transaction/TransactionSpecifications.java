package com.budgetai.transaction;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

final class TransactionSpecifications {

	private TransactionSpecifications() {
	}

	/** Filtros nulos são ignorados. */
	static Specification<Transaction> withFilters(LocalDate start, LocalDate end, TransactionType type,
			Category category) {
		return (root, query, builder) -> {
			List<Predicate> predicates = new ArrayList<>();
			if (start != null) {
				predicates.add(builder.greaterThanOrEqualTo(root.get("date"), start));
			}
			if (end != null) {
				predicates.add(builder.lessThanOrEqualTo(root.get("date"), end));
			}
			if (type != null) {
				predicates.add(builder.equal(root.get("type"), type));
			}
			if (category != null) {
				predicates.add(builder.equal(root.get("category"), category));
			}
			return builder.and(predicates.toArray(Predicate[]::new));
		};
	}

}
