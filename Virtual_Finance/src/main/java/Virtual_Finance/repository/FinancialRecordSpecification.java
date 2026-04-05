package Virtual_Finance.repository;

import Virtual_Finance.entity.FinancialRecord;
import Virtual_Finance.enums.RecordType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class FinancialRecordSpecification {

	private FinancialRecordSpecification() {
	}

	public static Specification<FinancialRecord> withFilters(
			LocalDate from,
			LocalDate to,
			String category,
			RecordType type) {
		return (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();
			predicates.add(cb.isFalse(root.get("deleted")));
			if (from != null) {
				predicates.add(cb.greaterThanOrEqualTo(root.get("date"), from));
			}
			if (to != null) {
				predicates.add(cb.lessThanOrEqualTo(root.get("date"), to));
			}
			if (category != null && !category.isBlank()) {
				predicates.add(cb.equal(cb.lower(root.get("category")), category.trim().toLowerCase()));
			}
			if (type != null) {
				predicates.add(cb.equal(root.get("type"), type));
			}
			return cb.and(predicates.toArray(Predicate[]::new));
		};
	}
}
