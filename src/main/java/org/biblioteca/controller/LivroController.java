package org.biblioteca.controller;

import lombok.RequiredArgsConstructor;
import org.biblioteca.dto.LivroDadosDTO;
import org.biblioteca.entity.Autor;
import org.biblioteca.entity.Editora;
import org.biblioteca.entity.Livro;
import org.biblioteca.exception.IntegracaoException;
import org.biblioteca.exception.IsbnDuplicadoException;
import org.biblioteca.integration.OpenLibraryService;
import org.biblioteca.service.AutorService;
import org.biblioteca.service.EditoraService;
import org.biblioteca.service.LivroService;

import java.util.List;
import java.util.Optional;

/**
 * Fachada entre a camada de visão e os serviços de negócio.
 * Expõe métodos simplificados para as telas, tratando exceções
 * e retornando mensagens de erro amigáveis.
 */
@RequiredArgsConstructor
public class LivroController {
    private final LivroService livroService;
    private final EditoraService editoraService;
    private final AutorService autorService;
    private final OpenLibraryService openLibraryService;


    public List<Livro> listarTodos() {
        return livroService.listarTodosLivros();
    }

    public Optional<Livro> buscarPorId(Long id) {
        return livroService.buscarLivroPorId(id);
    }

    /**
     * @param livro entidade com os dados
     * @return Optional vazio se salvou, ou preenchido com a mensagem de erro
     */
    public Optional<String> salvar(Livro livro) {
        try {
            livroService.salvarLivro(livro);
            return Optional.empty();
        } catch (
                IsbnDuplicadoException e) {
            return Optional.of("ISBN \"" + e.getIsbn() + "\" já está em uso.");
        } catch (
                IntegracaoException e) {
            return Optional.of("Erro no serviço " + e.getServico() + ": " + e.getMessage());
        } catch (Exception e) {
            return Optional.of("Erro interno: " + e.getMessage());
        }
    }

    public Optional<String> atualizar(Livro livro) {
        try {
            livroService.atualizarLivro(livro);
            return Optional.empty();
        } catch (IsbnDuplicadoException e) {
            return Optional.of("ISBN \"" + e.getIsbn() + "\" já está em uso.");
        } catch (IntegracaoException e) {
            return Optional.of("Erro no serviço " + e.getServico() + ": " + e.getMessage());
        } catch (Exception e) {
            return Optional.of("Erro interno: " + e.getMessage());
        }
    }

    public Optional<String> excluir(Long id) {
        try {
            livroService.excluirLivro(id);
            return Optional.empty();
        } catch (Exception e) {
            return Optional.of(e.getMessage());
        }
    }

    public List<Livro> pesquisar(String filtro) {
        return livroService.pesquisarLivro(filtro);
    }


    /**
     * @param isbn ISBN de 10 ou 13 dígitos
     * @return dados do livro obtidos da OpenLibrary
     * @throws IntegracaoException se a API falhar ou o ISBN não for encontrado
     */
    public LivroDadosDTO buscarPorIsbn(String isbn) {
        return openLibraryService.buscarPorIsbn(isbn);
    }

    public List<Editora> listarEditoras() {
        return editoraService.buscarEditoras();
    }

    public Editora buscarOuCriarEditora(String nome) {
        return editoraService.buscarOuCriarEditora(nome);
    }

    public List<Autor> listarAutores() {
        return autorService.buscarAutores();
    }

    public Autor buscarOuCriarAutor(String nome) {
        return autorService.buscarOuCriarAutor(nome);
    }
}
