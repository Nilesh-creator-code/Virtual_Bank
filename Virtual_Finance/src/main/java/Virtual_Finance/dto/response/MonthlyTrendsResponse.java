package Virtual_Finance.dto.response;

import Virtual_Finance.enums.RecordType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyTrendsResponse {

	private List<Point> points;

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Point {
		private int year;
		private int month;
		private RecordType type;
		private BigDecimal totalAmount;
	}
}
