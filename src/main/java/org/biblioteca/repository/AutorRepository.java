package org.biblioteca.repository;

import jakarta.persistence.EntityManager;
import org.biblioteca.entity.Autor;

import java.util.Optional;

/**
 * Repositório de operações com a entidade {@link Autor}.
 */
public class AutorRepository extends AbstractRepository<Autor, Long> {

    /**
     * @param em EntityManager para operações com o banco
     */
    public AutorRepository(EntityManager em) {
        super(em, Autor.class);
    }

    public Optional<Autor> findByNome(String nome) {
        return em.createQuery("FROM Autor WHERE nome = :nome", Autor.class)
                .setParameter("nome", nome)
                .getResultStream()
                .findFirst();
    }
}
