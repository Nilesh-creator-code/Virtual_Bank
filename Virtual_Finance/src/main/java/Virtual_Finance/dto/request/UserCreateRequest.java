package Virtual_Finance.dto.request;

import Virtual_Finance.enums.Role;
import Virtual_Finance.enums.UserStatus;
import Virtual_Finance.util.validation.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCreateRequest {

	@NotBlank
	@Size(max = 120)
	private String name;

	@NotBlank
	@Email
	@Size(max = 180)
	private String email;

	@NotBlank
	@StrongPassword
	private String password;

	@NotNull
	private Role role;

	private UserStatus status;
}
