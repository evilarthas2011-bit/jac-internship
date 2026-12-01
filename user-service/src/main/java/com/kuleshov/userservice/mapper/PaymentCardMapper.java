package com.kuleshov.userservice.mapper;

import com.kuleshov.userservice.dto.PaymentCardCreateRequest;
import com.kuleshov.userservice.dto.PaymentCardResponse;
import com.kuleshov.userservice.entity.PaymentCard;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface PaymentCardMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "user", ignore = true)
    PaymentCard toEntity(PaymentCardCreateRequest request);

    PaymentCardResponse toResponse(PaymentCard card);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "user", ignore = true)
    void updateEntityFromRequest(PaymentCardCreateRequest request, @MappingTarget PaymentCard card);
}