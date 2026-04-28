package br.com.nt_consult.book_api.domain.repository;

import br.com.nt_consult.book_api.domain.entities.Livro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LivroRepository extends JpaRepository<Livro, Long> {

    String QUERY = """
               WHERE (:id IS NULL OR l.id = :id)
                    AND ((:titulo        IS NULL OR :titulo = '')        OR (:titulo        <> '' AND UPPER(TRIM(l.titulo))          LIKE CONCAT('%', UPPER(TRIM(:titulo       )),'%'))) 
                    AND ((:autor         IS NULL OR :autor  = '')        OR (:autor         <> '' AND UPPER(TRIM(l.autor))           LIKE CONCAT('%', UPPER(TRIM(:autor        )),'%'))) 
                    AND ((:anoPublicacao IS NULL OR :anoPublicacao = '') OR (:anoPublicacao <> '' AND UPPER(''||l.anoPublicacao||'') LIKE CONCAT('%', UPPER(TRIM(:anoPublicacao)),'%'))) 
            """;

    @Query("SELECT l FROM Livro l " + QUERY)
    List<Livro> findAllByFilter(Long id, String titulo, String autor, String anoPublicacao);

    @Query(
            value = "SELECT l FROM Livro l " + QUERY,
            countQuery = "SELECT COUNT(l) FROM Livro l" + QUERY
    )
    Page<Livro> pageable(Long id, String titulo, String autor, String anoPublicacao, Pageable pageable);

    @Query("SELECT (CASE WHEN(COUNT(l.id) > 0) THEN TRUE ELSE FALSE END) FROM Livro l" +
            "   WHERE (:id IS NULL OR l.id <> :id)" +
            "     AND (UPPER(TRIM(l.titulo)) = UPPER(TRIM(:titulo))) ")
    boolean existsByTitle(String titulo, Long id);
}