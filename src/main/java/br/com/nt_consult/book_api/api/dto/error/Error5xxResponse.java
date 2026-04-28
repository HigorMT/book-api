package br.com.nt_consult.book_api.api.dto.error;

import io.swagger.v3.oas.annotations.media.Schema;


@Schema(
        name = "Error500Response",
        description = "Estrutura padrão de erro retornada pela API",
        example = """
                {
                  "timestamp": "2026-04-28T12:00:00",
                  "status": 500,
                  "error": "INTERNAL_SERVER_ERROR",
                  "message": "Erro interno inesperado",
                  "path": "/v1/livro"
                }
                """
)
public class Error5xxResponse extends ErrorResponse {

    // TODO Serve apenas para fins de exemplificação de documentação

}
