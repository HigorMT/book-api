package br.com.nt_consult.book_api.api.dto.error;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(
        name = "ErrorResponse",
        description = "Estrutura padrão de erro retornada pela API",
        example = """
                {
                  "timestamp": "2026-04-28T12:00:00",
                  "status": 400,
                  "error": "BAD_REQUEST",
                  "message": "Erro de validação nos campos",
                  "path": "/v1/livro",
                  "fieldErrors": [
                    {
                      "field": "titulo",
                      "message": "O campo 'Título' deve ser informado."
                    }
                  ]
                }
                """
)
public class ErrorResponse {

    @Schema(description = "Código HTTP do erro", example = "400")
    private int status;

    @Schema(description = "Tipo do erro", example = "BAD_REQUEST")
    private String error;

    @Schema(description = "Mensagem resumida do erro", example = "Dados inválidos")
    private String message;

    @Schema(description = "Caminho da requisição", example = "/livro")
    private String path;

    @Schema(description = "Data/hora do erro", example = "2026-04-27T20:15:30")
    private LocalDateTime timestamp;

    @Schema(description = "Lista de erros de validação por campo")
    private List<FieldErrorDTO> fieldErrors;
}