package org.biblioteca.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.biblioteca.entity.Autor;
import org.biblioteca.repository.AutorRepository;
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
public class AutorServiceTest {
    @Mock
    EntityManager em;
    @Mock
    EntityTransaction tx;
    @Mock
    AutorRepository autorRepository;

    AutorService service;

    @BeforeEach
    void setUp() {
        service = new AutorService(em, autorRepository);
    }

    @Test
    void buscarAutores() {
        when(autorRepository.findAll()).thenReturn(List.of());
        assertTrue(service.buscarAutores().isEmpty());
    }

    @Test
    void buscarOuCriarExiste() {
        when(autorRepository.findByNome("AUTOR TESTE"))
                .thenReturn(Optional.of(new Autor(1L, "AUTOR TESTE")));

        Autor resultado = service.buscarOuCriarAutor("AUTOR TESTE");
        assertEquals(1L, resultado.getId());
        verify(em, never()).getTransaction();
    }

    @Test
    void buscarOuCriarNovo() {
        when(em.getTransaction()).thenReturn(tx);
        when(autorRepository.findByNome("NOVO AUTOR TESTE")).thenReturn(Optional.empty());
        when(autorRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        Autor resultado = service.buscarOuCriarAutor("NOVO AUTOR TESTE");
        verify(tx).begin();
        verify(tx).commit();
        assertEquals("NOVO AUTOR TESTE", resultado.getNome());
    }
}
