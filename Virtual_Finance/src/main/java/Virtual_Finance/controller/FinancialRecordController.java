package Virtual_Finance.controller;

import Virtual_Finance.dto.request.FinancialRecordCreateRequest;
import Virtual_Finance.dto.request.FinancialRecordUpdateRequest;
import Virtual_Finance.enums.RecordType;
import Virtual_Finance.service.FinancialRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/records")
@RequiredArgsConstructor
public class FinancialRecordController {

	private final FinancialRecordService financialRecordService;

	@GetMapping
	@PreAuthorize("hasAnyRole('VIEWER','ANALYST','ADMIN')")
	public ResponseEntity<?> list(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
			@RequestParam(required = false) String category,
			@RequestParam(required = false) RecordType type,
			@PageableDefault(size = 20, sort = "date") Pageable pageable) {
		return ResponseEntity.ok(financialRecordService.list(from, to, category, type, pageable));
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('VIEWER','ANALYST','ADMIN')")
	public ResponseEntity<?> getById(@PathVariable Long id) {
		return ResponseEntity.ok(financialRecordService.getById(id));
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<?> create(@Valid @RequestBody FinancialRecordCreateRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(financialRecordService.create(request));
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody FinancialRecordUpdateRequest request) {
		return ResponseEntity.ok(financialRecordService.update(id, request));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		financialRecordService.delete(id);
		return ResponseEntity.noContent().build();
	}

}
