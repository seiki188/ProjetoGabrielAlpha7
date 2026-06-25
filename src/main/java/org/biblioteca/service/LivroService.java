package org.biblioteca.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.biblioteca.entity.Livro;
import org.biblioteca.exception.IsbnDuplicadoException;
import org.biblioteca.repository.LivroRepository;

import java.util.List;
import java.util.Optional;

/**
 * Operações de negócio para {@link Livro}.
 * Valida regras (título obrigatório, ISBN único) antes de persistir ou alterar dados.
 */
public class LivroService {
    private final EntityManager em;
    private final LivroRepository livroRepository;

    public LivroService(EntityManager em) {
        this.em = em;
        this.livroRepository = new LivroRepository(em);
    }

    LivroService(EntityManager em, LivroRepository livroRepository) {
        this.em = em;
        this.livroRepository = livroRepository;
    }

    public List<Livro> listarTodosLivros() {
        return livroRepository.findAll();
    }

    public Optional<Livro> buscarLivroPorId(Long id) {
        return livroRepository.findById(id);
    }

    /**
     * @param livro entidade com os dados do livro
     * @return livro salvo com ID gerado
     * @throws IllegalArgumentException se título estiver em branco
     * @throws IsbnDuplicadoException   se o ISBN já estiver cadastrado
     */
    public Livro salvarLivro(Livro livro) {
        validarLivro(livro);

        EntityTransaction tx = em.getTransaction();
        tx.begin();
        try {
            Livro nova = livroRepository.save(livro);
            tx.commit();
            return nova;
        } catch (Exception e) {
            if (tx.isActive())
                tx.rollback();
            throw e;
        }
    }

    public void excluirLivro(Long id) {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        try {
            livroRepository.deleteById(id);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive())
                tx.rollback();
            throw e;
        }
    }

    public List<Livro> pesquisarLivro(String filtro) {
        return livroRepository.pesquisarLivro(filtro);
    }

    /**
     * @param livro entidade com os dados atualizados (deve conter o ID)
     * @return livro atualizado
     * @throws IllegalArgumentException se título estiver em branco
     * @throws IsbnDuplicadoException   se o ISBN já estiver cadastrado para outro livro
     */
    public Livro atualizarLivro(Livro livro) {
        validarLivro(livro);
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        try {
            Livro atualizada = livroRepository.update(livro);
            tx.commit();
            return atualizada;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        }
    }

    private void validarLivro(Livro livro) {
        if (livro.getTitulo() == null || livro.getTitulo().isBlank())
            throw new IllegalArgumentException("Título é obrigatório");

        if (livro.getIsbn() != null) {
            if (livro.getIsbn().isBlank())
                livro.setIsbn(null);
            else {
                Optional<Livro> existente = livroRepository.findByIsbn(livro.getIsbn());
                if (existente.isPresent() && !existente.get().getId().equals(livro.getId()))
                    throw new IsbnDuplicadoException(livro.getIsbn());
            }
        }
    }

    public Optional<Livro> buscarLivroPorTitulo(String titulo) {
        return livroRepository.findByTitulo(titulo);
    }

    public Optional<Livro> buscarLivroPorIsbn(String isbn) {
        return livroRepository.findByIsbn(isbn);
    }
}
