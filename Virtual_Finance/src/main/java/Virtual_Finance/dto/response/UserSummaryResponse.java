package Virtual_Finance.dto.response;

import Virtual_Finance.enums.Role;
import Virtual_Finance.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSummaryResponse {

	private Long id;
	private String name;
	private String email;
	private Role role;
	private UserStatus status;
}
