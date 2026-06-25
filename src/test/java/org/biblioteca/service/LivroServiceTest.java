package org.biblioteca.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.biblioteca.entity.Livro;
import org.biblioteca.exception.IsbnDuplicadoException;
import org.biblioteca.repository.LivroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LivroServiceTest {
    @Mock
    EntityManager em;

    @Mock
    EntityTransaction tx;

    @Mock
    LivroRepository livroRepository;

    LivroService service;

    @BeforeEach
    void setUp() {
        service = new LivroService(em, livroRepository);
    }


    @Test
    void listarTodos() {
        when(livroRepository.findAll()).thenReturn(List.of());
        assertTrue(service.listarTodosLivros().isEmpty());
    }

    @Test
    void buscarPorId() {
        when(livroRepository.findById(1L)).thenReturn(Optional.of(new Livro()));
        assertTrue(service.buscarLivroPorId(1L).isPresent());
    }

    @Test
    void salvarSucesso() {
        when(em.getTransaction()).thenReturn(tx);
        Livro livro = new Livro();
        livro.setTitulo("TESTE");
        when(livroRepository.save(livro)).thenReturn(livro);

        Livro resultado = service.salvarLivro(livro);
        verify(tx).begin();
        verify(tx).commit();
        assertSame(livro, resultado);
    }

    @Test
    void salvarTituloVazioExcecao() {
        Livro livro = new Livro();
        livro.setTitulo("");

        assertThrows(IllegalArgumentException.class, () -> service.salvarLivro(livro));
        verify(em, never()).getTransaction();
    }

    @Test
    void salvarIsbnDuplicadoExcecao() {
        Livro livro = new Livro();
        livro.setTitulo("TESTE");
        livro.setIsbn("123");
        when(livroRepository.findByIsbn("123")).thenReturn(Optional.of(new Livro()));

        Livro existente = new Livro();
        existente.setId(1L);
        existente.setIsbn("123");
        when(livroRepository.findByIsbn("123")).thenReturn(Optional.of(existente));

        assertThrows(IsbnDuplicadoException.class, () -> service.salvarLivro(livro));
        verify(em, never()).getTransaction();
    }

    @Test
    void salvarErroNoRepositoryRollback() {
        when(em.getTransaction()).thenReturn(tx);
        when(tx.isActive()).thenReturn(true);
        Livro livro = new Livro();
        livro.setTitulo("TESTE");
        when(livroRepository.save(livro)).thenThrow(new RuntimeException("ERRO"));

        assertThrows(RuntimeException.class, () -> service.salvarLivro(livro));
        verify(tx).begin();
        verify(tx).rollback();
        verify(tx, never()).commit();
    }

    @Test
    void excluirSucesso() {
        when(em.getTransaction()).thenReturn(tx);
        service.excluirLivro(1L);

        verify(tx).begin();
        verify(livroRepository).deleteById(1L);
        verify(tx).commit();
    }

    @Test
    void excluirErroNoRepositoryRollback() {
        when(em.getTransaction()).thenReturn(tx);
        when(tx.isActive()).thenReturn(true);
        doThrow(new RuntimeException("ERRO")).when(livroRepository).deleteById(1L);
        assertThrows(RuntimeException.class, () -> service.excluirLivro(1L));
        verify(tx).begin();
        verify(tx).rollback();
        verify(tx, never()).commit();
    }

    @Test
    void atualizarSucesso() {
        when(em.getTransaction()).thenReturn(tx);
        Livro livro = new Livro();
        livro.setTitulo("TESTE");
        when(livroRepository.update(livro)).thenReturn(livro);

        Livro resultado = service.atualizarLivro(livro);

        verify(tx).begin();
        verify(tx).commit();
        assertSame(livro, resultado);
    }

    @Test
    void atualizarErroNoRepositoryRollback() {
        when(em.getTransaction()).thenReturn(tx);
        when(tx.isActive()).thenReturn(true);

        Livro livro = new Livro();
        livro.setTitulo("TESTE");
        when(livroRepository.update(livro)).thenThrow(new RuntimeException("ERRO"));

        assertThrows(RuntimeException.class, () -> service.atualizarLivro(livro));
        verify(tx).begin();
        verify(tx).rollback();
        verify(tx, never()).commit();
    }

    @Test
    void pesquisar() {
        when(livroRepository.pesquisarLivro("TESTE")).thenReturn(List.of());
        assertTrue(service.pesquisarLivro("TESTE").isEmpty());
    }
}
