package Virtual_Finance.service;

import Virtual_Finance.config.JwtProperties;
import Virtual_Finance.dto.request.LoginRequest;
import Virtual_Finance.dto.response.AuthResponse;
import Virtual_Finance.dto.response.UserSummaryResponse;
import Virtual_Finance.entity.User;
import Virtual_Finance.mapper.UserMapper;
import Virtual_Finance.security.JwtUtil;
import Virtual_Finance.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

	private final UserMapper userMapper;
	private final AuthenticationManager authenticationManager;
	private final JwtUtil jwtUtil;
	private final JwtProperties jwtProperties;

	@Transactional(readOnly = true)
	public AuthResponse login(LoginRequest request) {
		Authentication auth = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(
						request.getEmail().trim().toLowerCase(),
						request.getPassword()));
		UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
		log.debug("Login success userId={}", principal.getId());
		return buildAuthResponse(principal);
	}

	private AuthResponse buildAuthResponse(UserPrincipal principal) {
		String token = jwtUtil.generateAccessToken(principal);
		UserSummaryResponse summary = userMapper.toSummary(toUserEntity(principal));
		return AuthResponse.builder()
				.accessToken(token)
				.tokenType("Bearer")
				.expiresInMs(jwtProperties.expirationMs())
				.user(summary)
				.build();
	}

	private User toUserEntity(UserPrincipal p) {
		User u = new User();
		u.setId(p.getId());
		u.setName(p.getName());
		u.setEmail(p.getEmail());
		u.setRole(p.getRole());
		u.setStatus(p.getStatus());
		return u;
	}
}
