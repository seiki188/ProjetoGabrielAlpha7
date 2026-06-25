package org.biblioteca.repository;

import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

/**
 * Repositório genérico que fornece operações CRUD básicas.
 *
 * @param <T>  tipo da entidade
 * @param <ID> tipo da chave primária
 */
public abstract class AbstractRepository<T, ID> {

    protected final EntityManager em;
    private final Class<T> entityClass;

    /**
     * @param em          EntityManager para operações com o banco
     * @param entityClass classe da entidade
     */
    protected AbstractRepository(EntityManager em, Class<T> entityClass) {
        this.em = em;
        this.entityClass = entityClass;
    }

    /**
     * Busca uma entidade pelo ID.
     *
     * @param id identificador
     * @return Optional com a entidade, ou vazio se não encontrada
     */
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(em.find(entityClass, id));
    }

    /**
     * Retorna uma página de entidades.
     *
     * @param offset posição inicial
     * @param limit  máximo de resultados
     * @return lista paginada
     */
    public List<T> findAll(int offset, int limit) {
        return em.createQuery("FROM " + entityClass.getSimpleName(), entityClass)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();
    }

    /**
     * Retorna todas as entidades.
     *
     * @return lista completa
     */
    public List<T> findAll() {
        return em.createQuery("FROM " + entityClass.getSimpleName(), entityClass)
                .getResultList();
    }

    /**
     * Persiste uma nova entidade (INSERT).
     *
     * @param entity entidade nova (id nulo)
     * @return a própria entidade gerenciada
     */
    public T save(T entity) {
        em.persist(entity);
        return entity;
    }

    /**
     * Atualiza uma entidade existente (UPDATE).
     *
     * @param entity entidade
     * @return entidade gerenciada (merged)
     */
    public T update(T entity) {
        return em.merge(entity);
    }

    /**
     * Remove uma entidade do banco.
     *
     * @param entity entidade a ser removida (managed ou detached)
     */
    public void delete(T entity) {
        em.remove(em.contains(entity) ? entity : em.merge(entity));
    }

    /**
     * Remove uma entidade pelo ID.
     *
     * @param id identificador
     */
    public void deleteById(ID id) {
        findById(id).ifPresent(this::delete);
    }
}


