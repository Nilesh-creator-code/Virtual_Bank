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
public class CategoryBreakdownResponse {

	private List<Item> items;

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Item {
		private String category;
		private RecordType type;
		private BigDecimal totalAmount;
	}
}
