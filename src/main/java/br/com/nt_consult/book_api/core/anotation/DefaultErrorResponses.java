package br.com.nt_consult.book_api.core.anotation;

import br.com.nt_consult.book_api.api.dto.error.Error5xxResponse;
import br.com.nt_consult.book_api.api.dto.error.ErrorResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@ApiResponses({
    @ApiResponse(
        responseCode = "400",
        description = "Erro de validação",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class), mediaType = APPLICATION_JSON_VALUE)
    ),

    @ApiResponse(
        responseCode = "500",
        description = "Erro interno",
        content = @Content(schema = @Schema(implementation = Error5xxResponse.class), mediaType = APPLICATION_JSON_VALUE)
    )
})
public @interface DefaultErrorResponses {}