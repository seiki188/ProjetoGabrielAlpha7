package org.biblioteca.repository;

import jakarta.persistence.EntityManager;
import org.biblioteca.entity.Livro;

import java.util.List;
import java.util.Optional;

/**
 * Repositório de operações com a entidade {@link Livro}.
 */
public class LivroRepository extends AbstractRepository<Livro, Long> {
    /**
     * @param em EntityManager para operações com o banco
     */
    public LivroRepository(EntityManager em) {
        super(em, Livro.class);
    }

    @Override
    public List<Livro> findAll() {
        String jpql = """
                SELECT DISTINCT l FROM Livro l
                LEFT JOIN FETCH l.editora
                LEFT JOIN FETCH l.autores
                """;
        return em.createQuery(jpql, Livro.class).getResultList();
    }

    /**
     * {@inheritDoc}
     * Inclui {@code LEFT JOIN FETCH} para editora, autores e livros semelhantes.
     */
    @Override
    public Optional<Livro> findById(Long id) {
        return em.createQuery("""                                                                                                                                                             
                SELECT DISTINCT l FROM Livro l                                                                                                                                                
                LEFT JOIN FETCH l.editora                                                                                                                                                     
                LEFT JOIN FETCH l.autores                                                                                                                                                     
                LEFT JOIN FETCH l.livrosSemelhantes                                                                                                                                           
                WHERE l.id = :id                                                                                                                                                              
                """, Livro.class).setParameter("id", id).getResultStream().findFirst();
    }

    public Optional<Livro> findByIsbn(String isbn) {
        return em.createQuery("FROM Livro WHERE isbn = :isbn", Livro.class).setParameter("isbn", isbn).getResultStream().findFirst();
    }

    /**
     * Busca livros cujo título, ISBN, nome da editora ou nome do autor
     * contenham o filtro informado (case-insensitive).
     *
     * @param filtro termo de busca
     * @return lista de livros correspondentes
     */
    public List<Livro> pesquisarLivro(String filtro) {
        if (filtro == null) filtro = "";

        String jpql = """
                SELECT DISTINCT l
                FROM Livro l
                    LEFT JOIN FETCH l.editora
                    LEFT JOIN FETCH l.autores
                WHERE LOWER(l.titulo)       LIKE LOWER(:filtro)
                   OR LOWER(l.isbn)         LIKE LOWER(:filtro)
                   OR LOWER(l.editora.nome) LIKE LOWER(:filtro)
                   OR CAST(FUNCTION('TO_CHAR', l.dataPublicacao, 'DD/MM/YYYY') AS string) LIKE :filtro
                   OR EXISTS (
                       SELECT a FROM Autor a
                       WHERE a MEMBER OF l.autores
                       AND LOWER(a.nome) LIKE LOWER(:filtro)
                   )
                """;

        return em.createQuery(jpql, Livro.class).setParameter("filtro", "%" + filtro + "%").getResultList();
    }

    public Optional<Livro> findByTitulo(String titulo) {
        return em.createQuery("FROM Livro WHERE LOWER(titulo) = LOWER(:titulo)", Livro.class)
                .setParameter("titulo", titulo)
                .getResultStream()
                .findFirst();
    }

}
