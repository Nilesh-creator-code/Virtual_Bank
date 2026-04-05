package Virtual_Finance.security;

import Virtual_Finance.config.JwtProperties;
import Virtual_Finance.enums.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HexFormat;

@Component
@RequiredArgsConstructor
public class JwtUtil {

	private static final String CLAIM_USER_ID = "uid";
	private static final String CLAIM_ROLE = "role";

	private final JwtProperties jwtProperties;

	public String generateAccessToken(UserPrincipal user) {
		Date now = new Date();
		Date exp = new Date(now.getTime() + jwtProperties.expirationMs());
		return Jwts.builder()
				.subject(user.getEmail())
				.claim(CLAIM_USER_ID, user.getId())
				.claim(CLAIM_ROLE, user.getRole().name())
				.issuedAt(now)
				.expiration(exp)
				.signWith(signingKey())
				.compact();
	}

	public String extractEmail(String token) {
		return parseClaims(token).getSubject();
	}

	public Long extractUserId(String token) {
		Object v = parseClaims(token).get(CLAIM_USER_ID);
		if (v instanceof Integer i) {
			return i.longValue();
		}
		if (v instanceof Long l) {
			return l;
		}
		throw new JwtException("Invalid token payload");
	}

	public Role extractRole(String token) {
		return Role.valueOf(parseClaims(token).get(CLAIM_ROLE, String.class));
	}

	public boolean validateToken(String token) {
		try {
			parseClaims(token);
			return true;
		} catch (JwtException | IllegalArgumentException e) {
			return false;
		}
	}

	private Claims parseClaims(String token) {
		return Jwts.parser()
				.verifyWith(signingKey())
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}

	private SecretKey signingKey() {
		String raw = jwtProperties.secret().trim();
		byte[] keyBytes;
		if (raw.length() == 64 && raw.matches("[0-9a-fA-F]+")) {
			keyBytes = HexFormat.of().parseHex(raw);
		} else {
			keyBytes = Decoders.BASE64.decode(raw);
		}
		return Keys.hmacShaKeyFor(keyBytes);
	}
}
