package Virtual_Finance.controller;

import Virtual_Finance.dto.request.UserCreateRequest;
import Virtual_Finance.dto.request.UserStatusPatchRequest;
import Virtual_Finance.dto.request.UserUpdateRequest;
import Virtual_Finance.dto.response.PagedResponse;
import Virtual_Finance.dto.response.UserSummaryResponse;
import Virtual_Finance.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

	private final UserService userService;

	@GetMapping
	public ResponseEntity<PagedResponse<UserSummaryResponse>> list(
			@PageableDefault(size = 20, sort = "id") Pageable pageable) {
		return ResponseEntity.ok(userService.list(pageable));
	}

	@GetMapping("/{id}")
	public ResponseEntity<UserSummaryResponse> getById(@PathVariable Long id) {
		return ResponseEntity.ok(userService.getById(id));
	}

	@PostMapping
	public ResponseEntity<UserSummaryResponse> create(@Valid @RequestBody UserCreateRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(userService.create(request));
	}

	@PutMapping("/{id}")
	public ResponseEntity<UserSummaryResponse> update(
			@PathVariable Long id,
			@Valid @RequestBody UserUpdateRequest request) {
		return ResponseEntity.ok(userService.update(id, request));
	}

	@PatchMapping("/{id}/status")
	public ResponseEntity<UserSummaryResponse> patchStatus(
			@PathVariable Long id,
			@Valid @RequestBody UserStatusPatchRequest request) {
		return ResponseEntity.ok(userService.updateStatus(id, request.getStatus()));
	}
}
