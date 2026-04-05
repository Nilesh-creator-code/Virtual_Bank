package Virtual_Finance.dto.request;

import Virtual_Finance.enums.Role;
import Virtual_Finance.enums.UserStatus;
import Virtual_Finance.util.validation.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateRequest {

	@Size(max = 120)
	private String name;

	@Email
	@Size(max = 180)
	private String email;

	@StrongPassword
	private String password;

	private Role role;

	private UserStatus status;
}
