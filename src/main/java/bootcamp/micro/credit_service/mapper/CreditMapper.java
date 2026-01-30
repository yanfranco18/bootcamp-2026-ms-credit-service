package bootcamp.micro.credit_service.mapper;

import bootcamp.micro.credit_service.controller.dto.CreditRequest;
import bootcamp.micro.credit_service.controller.dto.CreditResponse;
import bootcamp.micro.credit_service.repository.entity.Credit;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CreditMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "balanceDue", source = "initialBalanceDue")
    Credit toEntity(CreditRequest request);

    CreditResponse toResponse(Credit entity);
}
