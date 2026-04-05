package Virtual_Finance.dto.request;

import Virtual_Finance.enums.UserStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserStatusPatchRequest {

	@NotNull
	private UserStatus status;
}
