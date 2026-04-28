package br.com.nt_consult.book_api.api.dto.livro;

import br.com.nt_consult.book_api.api.dto.common.CommonMapper;
import br.com.nt_consult.book_api.domain.entities.Livro;
import org.mapstruct.Mapper;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface LivroMapper extends CommonMapper<Livro, LivroResponse, LivroRequest> {


}
