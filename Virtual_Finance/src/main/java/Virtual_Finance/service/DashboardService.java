package Virtual_Finance.service;

import Virtual_Finance.dto.response.CategoryBreakdownResponse;
import Virtual_Finance.dto.response.DashboardSummaryResponse;
import Virtual_Finance.dto.response.FinancialRecordResponse;
import Virtual_Finance.dto.response.FinancialRecordViewerResponse;
import Virtual_Finance.dto.response.MonthlyTrendsResponse;
import Virtual_Finance.dto.response.RecentTransactionsResponse;
import Virtual_Finance.enums.RecordType;
import Virtual_Finance.enums.Role;
import Virtual_Finance.mapper.FinancialRecordMapper;
import Virtual_Finance.repository.FinancialRecordRepository;
import Virtual_Finance.security.UserPrincipal;
import Virtual_Finance.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

	private static final int RECENT_LIMIT = 5;

	private final FinancialRecordRepository financialRecordRepository;
	private final FinancialRecordMapper financialRecordMapper;

	@Transactional(readOnly = true)
	public DashboardSummaryResponse summary(LocalDate from, LocalDate to) {
		BigDecimal income = nz(financialRecordRepository.sumAmountByTypeAndDateRange(RecordType.INCOME, from, to));
		BigDecimal expenses = nz(financialRecordRepository.sumAmountByTypeAndDateRange(RecordType.EXPENSE, from, to));
		return DashboardSummaryResponse.builder()
				.totalIncome(income)
				.totalExpenses(expenses)
				.netBalance(income.subtract(expenses))
				.build();
	}

	@Transactional(readOnly = true)
	public CategoryBreakdownResponse categoryBreakdown(LocalDate from, LocalDate to) {
		List<Object[]> rows = financialRecordRepository.sumByCategoryGrouped(from, to);
		List<CategoryBreakdownResponse.Item> items = new ArrayList<>();
		for (Object[] row : rows) {
			String category = (String) row[0];
			BigDecimal total = row[1] instanceof BigDecimal b ? b : BigDecimal.valueOf(((Number) row[1]).doubleValue());
			RecordType type = RecordType.valueOf(row[2].toString());
			items.add(CategoryBreakdownResponse.Item.builder()
					.category(category)
					.type(type)
					.totalAmount(total.setScale(4, RoundingMode.HALF_UP))
					.build());
		}
		return CategoryBreakdownResponse.builder().items(items).build();
	}

	@Transactional(readOnly = true)
	public MonthlyTrendsResponse monthlyTrends(LocalDate from, LocalDate to) {
		List<Object[]> rows = financialRecordRepository.monthlyTrendsAggregated(from, to);
		List<MonthlyTrendsResponse.Point> points = new ArrayList<>();
		for (Object[] row : rows) {
			int year = ((Number) row[0]).intValue();
			int month = ((Number) row[1]).intValue();
			RecordType type = RecordType.valueOf(row[2].toString());
			BigDecimal total = row[3] instanceof BigDecimal b ? b : BigDecimal.valueOf(((Number) row[3]).doubleValue());
			points.add(MonthlyTrendsResponse.Point.builder()
					.year(year)
					.month(month)
					.type(type)
					.totalAmount(total.setScale(4, RoundingMode.HALF_UP))
					.build());
		}
		return MonthlyTrendsResponse.builder().points(points).build();
	}

	@Transactional(readOnly = true)
	public RecentTransactionsResponse recentTransactions() {
		UserPrincipal user = SecurityUtil.currentUser();
		var page = financialRecordRepository.findByDeletedFalseOrderByDateDescIdDesc(
				PageRequest.of(0, RECENT_LIMIT));
		if (user.getRole() == Role.VIEWER) {
			List<FinancialRecordViewerResponse> limited = page.getContent().stream()
					.map(financialRecordMapper::toViewerResponse)
					.toList();
			return RecentTransactionsResponse.builder().limitedRecords(limited).build();
		}
		List<FinancialRecordResponse> full = page.getContent().stream()
				.map(financialRecordMapper::toResponse)
				.toList();
		return RecentTransactionsResponse.builder().records(full).build();
	}

	private static BigDecimal nz(BigDecimal v) {
		return v == null ? BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP) : v.setScale(4, RoundingMode.HALF_UP);
	}
}
