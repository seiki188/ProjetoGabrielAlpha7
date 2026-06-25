package org.biblioteca.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.biblioteca.entity.Autor;
import org.biblioteca.repository.AutorRepository;

import java.util.List;
import java.util.Optional;

/**
 * Operações de negócio para {@link Autor}.
 * Cria automaticamente autores inexistentes durante importações e cadastros.
 */
public class AutorService {
    private final EntityManager em;
    private final AutorRepository autorRepository;

    public AutorService(EntityManager em) {
        this.em = em;
        this.autorRepository = new AutorRepository(em);
    }

    AutorService(EntityManager em, AutorRepository autorRepository) {
        this.em = em;
        this.autorRepository = autorRepository;
    }

    /**
     * @return lista de todos os autores cadastrados
     */
    public List<Autor> buscarAutores() {
        return autorRepository.findAll();
    }

    /**
     * Busca um autor pelo nome ou cria um novo registro se não existir.
     *
     * @param nome nome do autor
     * @return autor existente ou recém-criado
     */
    public synchronized Autor buscarOuCriarAutor(String nome) {
        Optional<Autor> autor = autorRepository.findByNome(nome);
        if (autor.isPresent()) {
            return autor.get();
        }
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        try {
            Autor nova = autorRepository.save(new Autor(null, nome));
            tx.commit();
            return nova;
        } catch (Exception e) {
            if (tx.isActive())
                tx.rollback();
            throw e;
        }
    }
}
