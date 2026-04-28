package br.com.nt_consult.book_api.api.dto.livro;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import static br.com.nt_consult.book_api.utils.StringUtils.valueOrDefault;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "LivroFilter", description = "Filtros para busca de livros")
public class LivroFilter {

    @Schema(description = "ID do livro", example = "1")
    private Long id;

    @Schema(description = "Título do livro (busca parcial)", example = "Clean")
    private String titulo;

    @Schema(description = "Nome do autor (busca parcial)", example = "Martin")
    private String autor;

    @Schema(description = "Ano de publicação", example = "2008")
    private Long anoPublicacao;

    @Override
    public String toString() {
        return "LivroFilter {" +
                "  id=" + valueOrDefault(id) +
                ", titulo='" + valueOrDefault(titulo) + '\'' +
                ", autor='" + valueOrDefault(autor) + '\'' +
                ", anoPublicacao=" + valueOrDefault(anoPublicacao) +
                " }";
    }
}
