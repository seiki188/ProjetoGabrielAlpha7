package org.biblioteca.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.biblioteca.entity.Editora;
import org.biblioteca.repository.EditoraRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EditoraServiceTest {
    @Mock
    EntityManager em;
    @Mock
    EntityTransaction tx;
    @Mock
    EditoraRepository editoraRepository;

    EditoraService service;

    @BeforeEach
    void setUp() {
        service = new EditoraService(em, editoraRepository);
    }

    @Test
    void buscarEditoras() {
        when(editoraRepository.findAll()).thenReturn(List.of());
        assertTrue(service.buscarEditoras().isEmpty());
    }

    @Test
    void buscarOuCriarExiste() {
        when(editoraRepository.findByNome("EDITORA TESTE"))
                .thenReturn(Optional.of(new Editora(1L, "EDITORA TESTE")));

        Editora resultado = service.buscarOuCriarEditora("EDITORA TESTE");
        assertEquals(1L, resultado.getId());
        verify(em, never()).getTransaction();
    }

    @Test
    void buscarOuCriarNovo() {
        when(em.getTransaction()).thenReturn(tx);
        when(editoraRepository.findByNome("NOVA EDITORA TESTE")).thenReturn(Optional.empty());
        when(editoraRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Editora resultado = service.buscarOuCriarEditora("NOVA EDITORA TESTE");
        verify(tx).begin();
        verify(tx).commit();
        assertEquals("NOVA EDITORA TESTE", resultado.getNome());
    }
}
