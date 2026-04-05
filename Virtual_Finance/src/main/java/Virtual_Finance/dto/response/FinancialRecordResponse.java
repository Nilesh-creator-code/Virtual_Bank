package Virtual_Finance.dto.response;

import Virtual_Finance.enums.RecordType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinancialRecordResponse {

	private Long id;
	private BigDecimal amount;
	private RecordType type;
	private String category;
	private LocalDate date;
	private String description;
	private UserSummaryResponse createdBy;
	private Instant createdAt;
	private Instant updatedAt;
}
