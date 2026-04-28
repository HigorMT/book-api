package br.com.nt_consult.book_api.api.dto.error;

import io.swagger.v3.oas.annotations.media.Schema;


@Schema(
        name = "Error404Response",
        description = "Estrutura padrão de erro retornada pela API",
        example = """
                {
                  "timestamp": "2026-04-28T12:00:00",
                  "status": 404,
                  "error": "NOT_FOUND",
                  "message": "Registro com ID 245 não encontrado.",
                  "path": "/v1/livro/245"
                }
                """
)
public class Error4xxResponse extends ErrorResponse {

    // TODO Serve apenas para fins de exemplificação de documentação

}
