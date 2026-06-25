package org.biblioteca.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.biblioteca.entity.Editora;
import org.biblioteca.repository.EditoraRepository;

import java.util.List;
import java.util.Optional;

/**
 * Operações de negócio para {@link Editora}.
 * Cria automaticamente editoras inexistentes durante importações e cadastros.
 */
public class EditoraService {
    private final EntityManager em;
    private final EditoraRepository editoraRepository;

    public EditoraService(EntityManager em) {
        this.em = em;
        this.editoraRepository = new EditoraRepository(em);
    }

    EditoraService(EntityManager em, EditoraRepository editoraRepository) {
        this.em = em;
        this.editoraRepository = editoraRepository;
    }

    /**
     * @return lista de todas as editoras cadastradas
     */
    public List<Editora> buscarEditoras() {
        return editoraRepository.findAll();
    }

    /**
     * Busca uma editora pelo nome ou cria um novo registro se não existir.
     *
     * @param nome nome da editora
     * @return editora existente ou recém-criada
     */
    public synchronized Editora buscarOuCriarEditora(String nome) {
        Optional<Editora> editora = editoraRepository.findByNome(nome);
        if (editora.isPresent()) {
            return editora.get();
        }
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        try {
            Editora nova = editoraRepository.save(new Editora(null, nome));
            tx.commit();
            return nova;
        } catch (Exception e) {
            if (tx.isActive())
                tx.rollback();
            throw e;
        }
    }
}
