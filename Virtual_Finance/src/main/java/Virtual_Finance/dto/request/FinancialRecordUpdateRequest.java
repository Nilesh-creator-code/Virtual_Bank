package Virtual_Finance.dto.request;

import Virtual_Finance.enums.RecordType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinancialRecordUpdateRequest {

	@DecimalMin(value = "0.0001", inclusive = true, message = "Amount must be positive")
	private BigDecimal amount;

	private RecordType type;

	@Size(max = 100)
	private String category;

	private LocalDate date;

	@Size(max = 2000)
	private String description;
}
