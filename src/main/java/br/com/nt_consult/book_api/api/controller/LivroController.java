package br.com.nt_consult.book_api.api.controller;

import br.com.nt_consult.book_api.api.dto.error.Error4xxResponse;
import br.com.nt_consult.book_api.api.dto.error.Error5xxResponse;
import br.com.nt_consult.book_api.api.dto.livro.LivroFilter;
import br.com.nt_consult.book_api.api.dto.livro.LivroRequest;
import br.com.nt_consult.book_api.api.dto.livro.LivroResponse;
import br.com.nt_consult.book_api.core.anotation.DefaultErrorResponses;
import br.com.nt_consult.book_api.domain.service.LivroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/v1/livro")
@Tag(name = "API de Gerenciamento de Livros", description = "Endpoints responsáveis pelo gerenciamento de livros")
public class LivroController {

    private final LivroService service;

    @GetMapping("/{id}")
    @Operation(
            summary = "Busca um livro pelo ID",
            description = "Retorna os dados de um livro específico a partir do ID informado"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Livro encontrado com sucesso",
                    content = @Content(schema = @Schema(implementation = LivroResponse.class), mediaType = APPLICATION_JSON_VALUE)
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Livro não encontrado",
                    content = @Content(schema = @Schema(implementation = Error4xxResponse.class), mediaType = APPLICATION_JSON_VALUE)
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno inesperado",
                    content = @Content(schema = @Schema(implementation = Error5xxResponse.class), mediaType = APPLICATION_JSON_VALUE)
            )
    })
    public ResponseEntity<LivroResponse> findById(
            @Parameter(description = "ID do livro", example = "1", required = true)
            @PathVariable Long id) {

        log.info("[LivroController] GET /livro/{} - Início", id);

        LivroResponse response = service.findResponseById(id);

        log.info("[LivroController] GET /livro/{} - Sucesso", id);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/all")
    @Operation(
            summary = "Busca livros com filtros",
            description = "Retorna uma lista de livros com base nos filtros informados"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista retornada com sucesso",
                    content = @Content(schema = @Schema(implementation = LivroResponse.class), mediaType = APPLICATION_JSON_VALUE)
            )
    })
    public ResponseEntity<List<LivroResponse>> findAll(
            @Parameter(description = "Filtros para busca de livros")
            LivroFilter filter) {

        log.info("[LivroController] GET /livro/all - Início | Filtros: {}", filter);

        List<LivroResponse> response = service.findAll(filter);

        log.info("[LivroController] GET /livro/all - Sucesso | Total: {}", response.size());
        return ResponseEntity.ok(response);
    }


    @GetMapping("/pageable")
    @Operation(
            summary = "Busca paginada de livros",
            description = "Retorna uma lista paginada de livros com base nos filtros informados"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Página retornada com sucesso",
                    content = @Content(schema = @Schema(implementation = LivroResponse.class), mediaType = APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "content": [
                                                {
                                                  "id": 1,
                                                  "titulo": "Clean Code",
                                                  "autor": "Robert C. Martin",
                                                  "anoPublicacao": 2008
                                                }
                                              ],
                                              "totalElements": 1,
                                              "totalPages": 1,
                                              "size": 10,
                                              "number": 0
                                            }
                                            """
                            ))
            )
    })
    public ResponseEntity<Page<LivroResponse>> findAll(
            @Parameter(description = "Filtros para busca de livros")
            LivroFilter filter,

            @Parameter(description = "Informações de paginação (page, size, sort)")
            @PageableDefault Pageable pageable) {

        log.info("[LivroController] GET /livro/pageable - Início | Filtros: {} | Pageable: {}", filter, pageable);

        Page<LivroResponse> response = service.pageable(filter, pageable);

        log.info("[LivroController] GET /livro/pageable - Sucesso | Página: {} | Total: {}",
                response.getNumber(), response.getTotalElements());

        return ResponseEntity.ok(response);
    }


    @PostMapping
    @Operation(
            summary = "Cria um novo livro",
            description = "Cria um novo livro com base nos dados informados no payload"
    )
    @DefaultErrorResponses
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Livro criado com sucesso",
                    content = @Content(schema = @Schema(implementation = LivroResponse.class), mediaType = APPLICATION_JSON_VALUE)
            ),
    })
    public ResponseEntity<LivroResponse> create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Dados para criação do livro",
                    required = true,
                    content = @Content(schema = @Schema(implementation = LivroRequest.class))
            )
            @Valid @RequestBody LivroRequest request) {

        log.info("[LivroController] POST /livro - Início | Payload: {}", request);

        LivroResponse response = service.create(request);

        log.info("[LivroController] POST /livro - Sucesso | ID: {}", response.getId());
        return ResponseEntity.status(CREATED).body(response);
    }


    @PutMapping("/{id}")
    @Operation(
            summary = "Atualiza um livro",
            description = "Atualiza os dados de um livro existente a partir do ID"
    )
    @DefaultErrorResponses
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Livro atualizado com sucesso",
                    content = @Content(schema = @Schema(implementation = LivroResponse.class), mediaType = APPLICATION_JSON_VALUE)
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Recurso não encontrado",
                    content = @Content(schema = @Schema(implementation = Error4xxResponse.class), mediaType = APPLICATION_JSON_VALUE)
            )
    })
    public ResponseEntity<LivroResponse> update(
            @Parameter(description = "ID do livro", example = "1", required = true)
            @PathVariable Long id,
            @Valid @RequestBody LivroRequest request) {

        log.info("[LivroController] PUT /livro/{} - Início | Payload: {}", id, request);

        request.setId(id);
        LivroResponse response = service.update(id, request);

        log.info("[LivroController] PUT /livro/{} - Sucesso", id);
        return ResponseEntity.ok(response);
    }


    @DeleteMapping("/{id}")
    @Operation(
            summary = "Remove um livro",
            description = "Remove um livro existente a partir do ID informado"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Livro removido com sucesso"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Livro não Encontrado",
                    content = @Content(schema = @Schema(implementation = Error4xxResponse.class), mediaType = APPLICATION_JSON_VALUE)
            ),
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID do livro", example = "1", required = true)
            @PathVariable Long id) {

        log.info("[LivroController] DELETE /livro/{} - Início", id);

        service.deleteById(id);

        log.info("[LivroController] DELETE /livro/{} - Sucesso", id);
        return ResponseEntity.noContent().build();
    }


}
