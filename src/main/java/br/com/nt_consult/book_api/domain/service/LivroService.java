package br.com.nt_consult.book_api.domain.service;

import br.com.nt_consult.book_api.api.dto.livro.LivroFilter;
import br.com.nt_consult.book_api.api.dto.livro.LivroMapper;
import br.com.nt_consult.book_api.api.dto.livro.LivroRequest;
import br.com.nt_consult.book_api.api.dto.livro.LivroResponse;
import br.com.nt_consult.book_api.domain.entities.Livro;
import br.com.nt_consult.book_api.domain.exception.DataNotFoundException;
import br.com.nt_consult.book_api.domain.exception.ValidationException;
import br.com.nt_consult.book_api.domain.repository.LivroRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static br.com.nt_consult.book_api.utils.StringUtils.valueOrDefault;
import static java.lang.String.format;
import static java.lang.String.valueOf;

@Slf4j
@Service
@RequiredArgsConstructor
public class LivroService {

    private final LivroRepository repository;
    private final LivroMapper mapper;

    @Transactional
    public LivroResponse create(LivroRequest request) {
        log.info("[LivroService] --> Iniciando processo de persistencia do registro de Livro");

        validation(request);

        Livro entity = mapper.toEntity(request);
        entity.setId(null);

        Livro entityAfterSave = repository.save(entity);

        log.info("[LivroService] --> Persistencia do registro realizada com sucesso.");

        return mapper.toResponse(entityAfterSave);
    }

    @Transactional
    public LivroResponse update(Long id, LivroRequest request) {
        log.info("[LivroService] --> Iniciando processo de atualização do registro de Livro com o ID {}", id);

        validation(request);

        Livro dataBase = findById(id);

        Livro entity = mapper.toEntity(request);
        entity.setId(dataBase.getId());

        Livro entityAfterSave = repository.save(entity);

        log.info("[LivroService] --> Atualização do registro realizada com sucesso.");

        return mapper.toResponse(entityAfterSave);
    }

    @Transactional
    public void deleteById(Long id) {
        log.info("[LivroService] --> Iniciando processo de exclusão do registro de Livro com ID {}", id);

        Livro dataBase = findById(id);
        repository.delete(dataBase);

        log.info("[LivroService] --> Exclusão do registro realizada com sucesso.");
    }

    @Transactional(readOnly = true)
    public Livro findById(Long id) {
        log.info("[LivroService] --> Iniciando processo de busca do registro de Livro com ID {}", id);

        Livro livro = repository.findById(id).orElseThrow(() -> new DataNotFoundException(format("Registro de Livro com ID %d não encontrado.", id)));

        log.info("[LivroService] --> Registro encontrado com sucesso.");

        return livro;
    }

    @Transactional(readOnly = true)
    public LivroResponse findResponseById(Long id) {
        Livro entity = findById(id);

        return mapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public List<LivroResponse> findAll(LivroFilter filter) {
        log.info("[LivroService] --> Iniciando processo de busca dos registros de Livro com base nos filtros informados.");

        List<Livro> entities = repository.findAllByFilter(filter.getId(), filter.getTitulo(), filter.getAutor(), valueOrDefault(filter.getAnoPublicacao(), ""));

        List<LivroResponse> responses = mapper.toResponse(entities);

        log.info("[LivroService] --> Processo de listagem finalizado com sucesso.");

        return responses;
    }

    @Transactional(readOnly = true)
    public Page<LivroResponse> pageable(LivroFilter filter, Pageable pageRequest) {
        log.info("[LivroService] --> Iniciando processo de busca dos registros de Livro de forma paginada com base nos filtros informados.");

        Page<Livro> entities = repository.pageable(filter.getId(), filter.getTitulo(), filter.getAutor(), valueOrDefault(filter.getAnoPublicacao(), ""), pageRequest);

        Page<LivroResponse> pageResponse = mapper.toPageResponse(entities);

        log.info("[LivroService] --> Processo de paginação finalizado com sucesso.");

        return pageResponse;
    }


    private void validation(LivroRequest request) {
        log.info("[LivroService] --> Iniciando processo de validação do registro de Livro");

        boolean existsByTitle = repository.existsByTitle(request.getTitulo(), request.getId());

        if (existsByTitle) {
            throw new ValidationException("já existe outro livro com esse título registrado no sistema.");
        }

        long currentYear = Long.parseLong(valueOf(LocalDate.now().getYear()));

        if (currentYear < request.getAnoPublicacao()) {
            throw new ValidationException("A data de publicação do livro não pode ser maior que o ano atual.");
        }

        log.info("[LivroService] --> Processo de validação do registro de Livro finalizado.");
    }

}
