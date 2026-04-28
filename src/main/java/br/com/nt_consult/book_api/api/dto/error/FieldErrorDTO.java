package br.com.nt_consult.book_api.api.dto.error;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "FieldError", description = "Detalhe de erro de validação por campo")
public class FieldErrorDTO {

    @Schema(description = "Nome do campo", example = "titulo")
    private String field;

    @Schema(description = "Mensagem do erro", example = "O campo 'Título' deve ser informado.")
    private String message;

}