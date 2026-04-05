package Virtual_Finance.config;

import Virtual_Finance.entity.User;
import Virtual_Finance.enums.Role;
import Virtual_Finance.enums.UserStatus;
import Virtual_Finance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

	private static final String ADMIN_EMAIL = "admin@virtualfinance.local";

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Override
	public void run(ApplicationArguments args) {
		if (userRepository.existsByEmailIgnoreCaseAndDeletedFalse(ADMIN_EMAIL)) {
			return;
		}
		User admin = User.builder()
				.name("System Admin")
				.email(ADMIN_EMAIL)
				.password(passwordEncoder.encode("Admin@pass1"))
				.role(Role.ADMIN)
				.status(UserStatus.ACTIVE)
				.deleted(false)
				.build();
		userRepository.save(admin);
		log.info("Seeded default admin user: {}", ADMIN_EMAIL);
	}
}
