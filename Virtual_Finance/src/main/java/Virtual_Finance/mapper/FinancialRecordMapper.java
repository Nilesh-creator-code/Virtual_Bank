package Virtual_Finance.mapper;

import Virtual_Finance.dto.request.FinancialRecordCreateRequest;
import Virtual_Finance.dto.request.FinancialRecordUpdateRequest;
import Virtual_Finance.dto.response.FinancialRecordResponse;
import Virtual_Finance.dto.response.FinancialRecordViewerResponse;
import Virtual_Finance.entity.FinancialRecord;
import Virtual_Finance.entity.User;
import org.mapstruct.BeanMapping;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
		componentModel = MappingConstants.ComponentModel.SPRING,
		unmappedTargetPolicy = ReportingPolicy.IGNORE,
		builder = @Builder(disableBuilder = true),
		uses = UserMapper.class)
public interface FinancialRecordMapper {

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "deleted", ignore = true)
	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)
	FinancialRecord toEntity(FinancialRecordCreateRequest request, User createdBy);

	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "createdBy", ignore = true)
	@Mapping(target = "deleted", ignore = true)
	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)
	void updateEntity(FinancialRecordUpdateRequest request, @MappingTarget FinancialRecord entity);

	@Mapping(target = "createdBy", source = "createdBy")
	FinancialRecordResponse toResponse(FinancialRecord entity);

	FinancialRecordViewerResponse toViewerResponse(FinancialRecord entity);
}
