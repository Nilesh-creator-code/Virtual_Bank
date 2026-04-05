package Virtual_Finance.dto.request;

import Virtual_Finance.enums.RecordType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class FinancialRecordCreateRequest {

	@NotNull
	@DecimalMin(value = "0.0001", inclusive = true, message = "Amount must be positive")
	private BigDecimal amount;

	@NotNull
	private RecordType type;

	@NotBlank
	@Size(max = 100)
	private String category;

	@NotNull
	private LocalDate date;

	@Size(max = 2000)
	private String description;
}
