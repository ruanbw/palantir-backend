package com.centerser.backend.converter;

import com.centerser.backend.entity.customer_service_link.CustomerServiceLink;
import com.centerser.backend.entity.customer_service_link.dto.SaveCustomerServiceLinkDto;
import com.centerser.backend.entity.customer_service_link.dto.UpdateCustomerServiceLinkDto;
import com.centerser.backend.entity.customer_service_link.vo.CustomerServiceLinkDetailVo;
import com.centerser.backend.entity.customer_service_link.vo.CustomerServiceLinkPageVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 客服链接转换器
 */
@Mapper
public interface CustomerServiceLinkConverter {

    CustomerServiceLinkConverter INSTANCE = Mappers.getMapper(CustomerServiceLinkConverter.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    CustomerServiceLink toEntity(SaveCustomerServiceLinkDto dto);

    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    CustomerServiceLink toEntity(UpdateCustomerServiceLinkDto dto);

    CustomerServiceLinkDetailVo toDetailVo(CustomerServiceLink entity);

    List<CustomerServiceLinkDetailVo> toDetailVoList(List<CustomerServiceLink> list);

    CustomerServiceLinkPageVo toPageVo(CustomerServiceLink entity);

    List<CustomerServiceLinkPageVo> toPageVoList(List<CustomerServiceLink> list);
}
