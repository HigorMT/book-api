package br.com.nt_consult.book_api.api.dto.common;

import org.springframework.data.domain.Page;

import java.util.List;

public interface CommonMapper <ENTITY, RESPONSE, REQUEST> {

    ENTITY toEntity(REQUEST request);

    RESPONSE toResponse(ENTITY entity);

    List<RESPONSE> toResponse(List<ENTITY> entities);

    default Page<RESPONSE> toPageResponse(Page<ENTITY> entityPage) {
        return entityPage.map(this::toResponse);
    }


}
