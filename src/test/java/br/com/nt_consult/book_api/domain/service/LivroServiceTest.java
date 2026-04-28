package br.com.nt_consult.book_api.domain.service;

import br.com.nt_consult.book_api.api.dto.livro.LivroFilter;
import br.com.nt_consult.book_api.api.dto.livro.LivroMapper;
import br.com.nt_consult.book_api.api.dto.livro.LivroRequest;
import br.com.nt_consult.book_api.api.dto.livro.LivroResponse;
import br.com.nt_consult.book_api.domain.entities.Livro;
import br.com.nt_consult.book_api.domain.exception.DataNotFoundException;
import br.com.nt_consult.book_api.domain.exception.ValidationException;
import br.com.nt_consult.book_api.domain.repository.LivroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LivroServiceTest {

    //<editor-fold desc="@Mocks" defaultstate="collapsed">

    @InjectMocks
    private LivroService service;

    @Mock
    private LivroRepository repository;

    @Mock
    private LivroMapper mapper;

    //</editor-fold>

    private LivroResponse response;
    private LivroRequest request;
    private Livro entity;

    @BeforeEach
    void setup() {

        request = LivroRequest.builder()
                .titulo("Clean Code")
                .anoPublicacao(2008L)
                .autor("Robert")
                .id(1L)
                .build();

        entity = Livro.builder()
                .titulo("Clean Code")
                .id(1L)
                .build();


        response = LivroResponse.builder()
                .titulo("Clean Code")
                .anoPublicacao(2008L)
                .autor("Robert")
                .id(1L)
                .build();

    }

    @Test
    @DisplayName("Criar Livro com sucesso")
    void shouldCreateLivroSuccessfully() {
        when(repository.existsByTitle(any(), any())).thenReturn(false);
        when(mapper.toResponse(entity)).thenReturn(response);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);

        LivroResponse result = service.create(request);

        assertNotNull(result);
        assertEquals(response.getId(), result.getId());

        verify(repository).save(entity);
    }

    @Test
    @DisplayName("Criar Livro quando título duplicado, deve lançar exception")
    void shouldThrowValidationExceptionWhenTitleAlreadyExists() {
        when(repository.existsByTitle(any(), any())).thenReturn(true);

        assertThrows(ValidationException.class, () -> service.create(request));

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Criar Livro quando ano publicação maior que o atual, deve lançar exception")
    void shouldThrowValidationExceptionWhenYearIsFuture() {
        when(repository.existsByTitle(any(), any())).thenReturn(false);

        request.setAnoPublicacao(9999L);

        assertThrows(ValidationException.class, () -> service.create(request));
    }

    @Test
    @DisplayName("Atualizar Livro com sucesso")
    void shouldUpdateLivroSuccessfully() {

        when(repository.existsByTitle(any(), any())).thenReturn(false);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);

        LivroResponse result = service.update(1L, request);

        assertNotNull(result);
        verify(repository).save(entity);
    }

    @Test
    @DisplayName("Deletar livro com sucesso")
    void shouldDeleteLivroSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));

        service.deleteById(1L);

        verify(repository).delete(entity);
    }

    @Test
    @DisplayName("Buscar registro de Livro pelo ID com sucesso")
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));

        Livro result = service.findById(1L);

        assertNotNull(result);
    }

    @Test
    @DisplayName("Buscar registro de Livro quando registro não encontrado, deve lançar exception")
    void shouldThrowWhenLivroNotFound() {
        when(repository.findById(any())).thenReturn(Optional.empty());

        assertThrows(DataNotFoundException.class, () -> service.findById(1L));
    }

    @Test
    @DisplayName("Buscar DTO de resposta do registro de Livro")
    void shouldFindResponseByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);

        LivroResponse result = service.findResponseById(1L);

        assertNotNull(result);
        assertEquals(response.getId(), result.getId());
    }

    @Test
    @DisplayName("Buscar todos os registros de livro com base nos filtros")
    void shouldFindAllSuccessfully() {
        LivroFilter filter = new LivroFilter(null, null, null, null);

        List<Livro> entities = List.of(entity);

        when(repository.findAllByFilter(any(), any(), any(), any())).thenReturn(entities);
        when(mapper.toResponse(entities)).thenReturn(List.of(response));

        List<LivroResponse> result = service.findAll(filter);

        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("Paginar os registros de livro com base nos filtros")
    void shouldReturnPageSuccessfully() {
        LivroFilter filter = new LivroFilter(null, null, null, null);

        PageRequest pageable = PageRequest.of(0, 10);
        Page<Livro> entityPage = new PageImpl<>(List.of(entity));

        Page<LivroResponse> responsePage = new PageImpl<>(List.of(response));

        when(repository.pageable(any(), any(), any(), any(), eq(pageable))).thenReturn(entityPage);

        when(mapper.toPageResponse(entityPage)).thenReturn(responsePage);

        Page<LivroResponse> result = service.pageable(filter, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

}
