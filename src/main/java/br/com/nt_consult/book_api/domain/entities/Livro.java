package br.com.nt_consult.book_api.domain.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode.Include;
import lombok.NoArgsConstructor;

import static jakarta.persistence.GenerationType.SEQUENCE;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_livro")
public class Livro {

    private static final String SEQUENCE_NAME = "seq_livro";

    @Id
    @Include
    @GeneratedValue(strategy = SEQUENCE, generator = SEQUENCE_NAME)
    @SequenceGenerator(name = SEQUENCE_NAME, sequenceName = SEQUENCE_NAME, allocationSize = 1)
    @Column(name = "id_livro")
    private Long id;

    @Column(name = "titulo", length = 300)
    private String titulo;

    @Column(name = "autor", length = 150)
    private String autor;

    @Column(name = "ano_publicacao")
    private Long anoPublicacao;


}
