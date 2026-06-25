package org.biblioteca.repository;

import jakarta.persistence.EntityManager;
import org.biblioteca.entity.Editora;

import java.util.Optional;

/**
 * Repositório de operações com a entidade {@link Editora}.
 */
public class EditoraRepository extends AbstractRepository<Editora, Long> {

    /**
     * @param em EntityManager para operações com o banco
     */
    public EditoraRepository(EntityManager em) {
        super(em, Editora.class);
    }

    public Optional<Editora> findByNome(String nome) {
        return em.createQuery("FROM Editora WHERE nome = :nome", Editora.class)
                .setParameter("nome", nome)
                .getResultStream()
                .findFirst();
    }
}
