package br.com.nt_consult.book_api.api.dto.livro;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "LivroRequest", description = "Objeto de entrada para criação ou atualização de um livro")
public class LivroRequest {

    @Schema(description = "ID do livro (usado apenas em atualizações)", example = "1")
    private Long id;

    @NotNull(message = "O campo 'Título' deve ser informado.")
    @NotBlank(message = "O campo 'Título' deve ser informado.")
    @Size(max = 300, message = "O campo 'Título' deve ter no máximo {max} caracteres.")
    @Schema(description = "Título do livro", example = "Clean Code", maxLength = 300, requiredMode = REQUIRED)
    private String titulo;

    @NotNull(message = "O campo 'Autor' deve ser informado.")
    @NotBlank(message = "O campo 'Autor' deve ser informado.")
    @Size(max = 150, message = "O campo 'Autor' deve ter no máximo {max} caracteres.")
    @Schema(description = "Nome do autor do livro", example = "Robert C. Martin", maxLength = 150, requiredMode = REQUIRED)
    private String autor;

    @NotNull(message = "O campo 'Ano Publicação' deve ser informado.")
    @Min(value = 1, message = "O campo 'Ano Publicação' deve ser maior ou igual ao ano '1'.")
    @Schema(description = "Ano de publicação do livro", example = "2008", minimum = "1", requiredMode = REQUIRED)
    private Long anoPublicacao;
}
