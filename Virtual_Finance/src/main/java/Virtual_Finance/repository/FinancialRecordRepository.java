package Virtual_Finance.repository;

import Virtual_Finance.entity.FinancialRecord;
import Virtual_Finance.enums.RecordType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface FinancialRecordRepository
		extends JpaRepository<FinancialRecord, Long>, JpaSpecificationExecutor<FinancialRecord> {

	@Query("""
			SELECT COALESCE(SUM(f.amount), 0) FROM FinancialRecord f
			WHERE f.deleted = false AND f.type = :type
			AND (:from IS NULL OR f.date >= :from)
			AND (:to IS NULL OR f.date <= :to)
			""")
	BigDecimal sumAmountByTypeAndDateRange(
			@Param("type") RecordType type,
			@Param("from") LocalDate from,
			@Param("to") LocalDate to);

	@Query("""
			SELECT f.category, COALESCE(SUM(f.amount), 0), f.type
			FROM FinancialRecord f
			WHERE f.deleted = false
			AND (:from IS NULL OR f.date >= :from)
			AND (:to IS NULL OR f.date <= :to)
			GROUP BY f.category, f.type
			ORDER BY f.category
			""")
	List<Object[]> sumByCategoryGrouped(
			@Param("from") LocalDate from,
			@Param("to") LocalDate to);

	@Query("""
			SELECT YEAR(f.date), MONTH(f.date), f.type, COALESCE(SUM(f.amount), 0)
			FROM FinancialRecord f
			WHERE f.deleted = false
			AND (:from IS NULL OR f.date >= :from)
			AND (:to IS NULL OR f.date <= :to)
			GROUP BY YEAR(f.date), MONTH(f.date), f.type
			ORDER BY YEAR(f.date), MONTH(f.date)
			""")
	List<Object[]> monthlyTrendsAggregated(
			@Param("from") LocalDate from,
			@Param("to") LocalDate to);

	@EntityGraph(attributePaths = "createdBy")
	Page<FinancialRecord> findByDeletedFalseOrderByDateDescIdDesc(Pageable pageable);
}
