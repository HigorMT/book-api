package br.com.nt_consult.book_api.api.dto.livro;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "LivroResponse", description = "Objeto de retorno com os dados de um livro")
public class LivroResponse {

    @Schema(description = "ID único do livro", example = "1")
    private Long id;

    @Schema(description = "Título do livro", example = "Clean Code")
    private String titulo;

    @Schema(description = "Nome do autor do livro", example = "Robert C. Martin")
    private String autor;

    @Schema(description = "Ano de publicação do livro", example = "2008")
    private Long anoPublicacao;

}
