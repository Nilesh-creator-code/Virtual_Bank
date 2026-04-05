package Virtual_Finance.service;

import Virtual_Finance.dto.request.UserCreateRequest;
import Virtual_Finance.dto.request.UserUpdateRequest;
import Virtual_Finance.dto.response.PagedResponse;
import Virtual_Finance.dto.response.UserSummaryResponse;
import Virtual_Finance.entity.User;
import Virtual_Finance.enums.UserStatus;
import Virtual_Finance.exception.ConflictException;
import Virtual_Finance.exception.ResourceNotFoundException;
import Virtual_Finance.mapper.UserMapper;
import Virtual_Finance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

	private final UserRepository userRepository;
	private final UserMapper userMapper;
	private final PasswordEncoder passwordEncoder;

	@Transactional(readOnly = true)
	public PagedResponse<UserSummaryResponse> list(Pageable pageable) {
		Page<User> page = userRepository.findByDeletedFalse(pageable);
		return toPaged(page.map(userMapper::toSummary));
	}

	@Transactional(readOnly = true)
	public UserSummaryResponse getById(Long id) {
		return userMapper.toSummary(findActive(id));
	}

	@Transactional
	public UserSummaryResponse create(UserCreateRequest request) {
		String email = request.getEmail().trim().toLowerCase();
		if (userRepository.existsByEmailIgnoreCaseAndDeletedFalse(email)) {
			throw new ConflictException("Email already exists");
		}
		User user = userMapper.toEntity(request);
		user.setEmail(email);
		user.setName(request.getName().trim());
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setStatus(request.getStatus() != null ? request.getStatus() : UserStatus.ACTIVE);
		user.setDeleted(false);
		user = userRepository.save(user);
		log.info("Admin created user id={}", user.getId());
		return userMapper.toSummary(user);
	}

	@Transactional
	public UserSummaryResponse update(Long id, UserUpdateRequest request) {
		User user = findActive(id);
		if (StringUtils.hasText(request.getEmail())) {
			String email = request.getEmail().trim().toLowerCase();
			if (!email.equalsIgnoreCase(user.getEmail())
					&& userRepository.existsByEmailIgnoreCaseAndDeletedFalse(email)) {
				throw new ConflictException("Email already exists");
			}
			user.setEmail(email);
		}
		if (StringUtils.hasText(request.getName())) {
			user.setName(request.getName().trim());
		}
		if (StringUtils.hasText(request.getPassword())) {
			user.setPassword(passwordEncoder.encode(request.getPassword()));
		}
		if (request.getRole() != null) {
			user.setRole(request.getRole());
		}
		if (request.getStatus() != null) {
			user.setStatus(request.getStatus());
		}
		user = userRepository.save(user);
		log.info("Admin updated user id={}", id);
		return userMapper.toSummary(user);
	}

	@Transactional
	public UserSummaryResponse updateStatus(Long id, UserStatus status) {
		User user = findActive(id);
		user.setStatus(status);
		user = userRepository.save(user);
		log.info("Admin set user id={} status={}", id, status);
		return userMapper.toSummary(user);
	}

	private User findActive(Long id) {
		return userRepository.findById(id)
				.filter(u -> !u.isDeleted())
				.orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
	}

	private <T> PagedResponse<T> toPaged(Page<T> page) {
		return PagedResponse.<T>builder()
				.content(page.getContent())
				.page(page.getNumber())
				.size(page.getSize())
				.totalElements(page.getTotalElements())
				.totalPages(page.getTotalPages())
				.last(page.isLast())
				.build();
	}
}
