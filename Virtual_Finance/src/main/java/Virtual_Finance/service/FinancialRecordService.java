package Virtual_Finance.service;

import Virtual_Finance.dto.request.FinancialRecordCreateRequest;
import Virtual_Finance.dto.request.FinancialRecordUpdateRequest;
import Virtual_Finance.dto.response.FinancialRecordResponse;
import Virtual_Finance.dto.response.FinancialRecordViewerResponse;
import Virtual_Finance.dto.response.PagedResponse;
import Virtual_Finance.entity.FinancialRecord;
import Virtual_Finance.entity.User;
import Virtual_Finance.enums.RecordType;
import Virtual_Finance.enums.Role;
import Virtual_Finance.exception.ResourceNotFoundException;
import Virtual_Finance.mapper.FinancialRecordMapper;
import Virtual_Finance.repository.FinancialRecordRepository;
import Virtual_Finance.repository.FinancialRecordSpecification;
import Virtual_Finance.repository.UserRepository;
import Virtual_Finance.security.UserPrincipal;
import Virtual_Finance.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class FinancialRecordService {

	private static final int VIEWER_MAX_PAGE_SIZE = 10;

	private final FinancialRecordRepository financialRecordRepository;
	private final UserRepository userRepository;
	private final FinancialRecordMapper financialRecordMapper;

	@Transactional(readOnly = true)
	public Object getById(Long id) {
		FinancialRecord record = findActive(id);
		UserPrincipal current = SecurityUtil.currentUser();
		if (current.getRole() == Role.VIEWER) {
			return financialRecordMapper.toViewerResponse(record);
		}
		return financialRecordMapper.toResponse(record);
	}

	@Transactional(readOnly = true)
	public Object list(
			LocalDate from,
			LocalDate to,
			String category,
			RecordType type,
			Pageable pageable) {
		UserPrincipal current = SecurityUtil.currentUser();
		Pageable effective = pageable;
		if (current.getRole() == Role.VIEWER) {
			int size = Math.min(pageable.getPageSize(), VIEWER_MAX_PAGE_SIZE);
			effective = PageRequest.of(pageable.getPageNumber(), size, pageable.getSort());
		}
		Specification<FinancialRecord> spec = FinancialRecordSpecification.withFilters(from, to, category, type);
		Page<FinancialRecord> page = financialRecordRepository.findAll(spec, effective);
		if (current.getRole() == Role.VIEWER) {
			return toPaged(page.map(financialRecordMapper::toViewerResponse));
		}
		return toPaged(page.map(financialRecordMapper::toResponse));
	}

	@Transactional
	public FinancialRecordResponse create(FinancialRecordCreateRequest request) {
		UserPrincipal principal = SecurityUtil.currentUser();
		User creator = userRepository.findById(principal.getId())
				.filter(u -> !u.isDeleted())
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		FinancialRecord entity = financialRecordMapper.toEntity(request, creator);
		entity = financialRecordRepository.save(entity);
		log.info("Created financial record id={} by user {}", entity.getId(), principal.getId());
		return financialRecordMapper.toResponse(entity);
	}

	@Transactional
	public FinancialRecordResponse update(Long id, FinancialRecordUpdateRequest request) {
		FinancialRecord entity = findActive(id);
		financialRecordMapper.updateEntity(request, entity);
		entity = financialRecordRepository.save(entity);
		log.info("Updated financial record id={}", id);
		return financialRecordMapper.toResponse(entity);
	}

	@Transactional
	public void delete(Long id) {
		FinancialRecord entity = findActive(id);
		entity.setDeleted(true);
		financialRecordRepository.save(entity);
		log.info("Soft-deleted financial record id={}", id);
	}

	private FinancialRecord findActive(Long id) {
		return financialRecordRepository.findById(id)
				.filter(r -> !r.isDeleted())
				.orElseThrow(() -> new ResourceNotFoundException("Financial record not found: " + id));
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
