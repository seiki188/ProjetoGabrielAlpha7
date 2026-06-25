package org.biblioteca.service;

import lombok.RequiredArgsConstructor;
import org.biblioteca.dto.LivroCsvDTO;
import org.biblioteca.dto.ResultadoImportacaoCsvDTO;
import org.biblioteca.entity.Autor;
import org.biblioteca.entity.Livro;
import org.biblioteca.util.DateUtils;

import java.util.*;

/**
 * Processa linhas de um arquivo CSV importado, criando ou atualizando livros.
 * A identificação de duplicatas ocorre primeiro por ISBN e depois por título.
 */
@RequiredArgsConstructor
public class ImportacaoService {
    private final LivroService livroService;
    private final AutorService autorService;
    private final EditoraService editoraService;

    /**
     * Importa uma lista de linhas do CSV, criando ou atualizando livros.
     *
     * @param linhas dados extraídos do arquivo CSV
     * @return resultado com contagem de sucessos e lista de erros por linha
     */
    public ResultadoImportacaoCsvDTO importar(List<LivroCsvDTO> linhas) {
        int sucesso = 0;
        List<String> erros = new ArrayList<>();

        for (int i = 0; i < linhas.size(); i++) {
            LivroCsvDTO dto = linhas.get(i);
            try {
                if (dto.getTitulo() == null || dto.getTitulo().isBlank()) {
                    erros.add("Linha " + (i + 1) + ": Título é obrigatório");
                    continue;
                }

                Livro livro = null;

                if (dto.getIsbn() != null && !dto.getIsbn().isBlank()) {
                    Optional<Livro> porIsbn = livroService.buscarLivroPorIsbn(dto.getIsbn().trim());
                    if (porIsbn.isPresent()) {
                        livro = porIsbn.get();
                    }
                }

                if (livro == null) {
                    Optional<Livro> porTitulo = livroService.buscarLivroPorTitulo(dto.getTitulo().trim());
                    if (porTitulo.isPresent()) {
                        livro = porTitulo.get();
                    }
                }

                if (livro == null) {
                    livro = new Livro();
                }


                livro.setTitulo(dto.getTitulo().trim());
                livro.setIsbn(dto.getIsbn() != null ? dto.getIsbn().trim() : null);

                if (dto.getEditora() != null && !dto.getEditora().isBlank())
                    livro.setEditora(editoraService.buscarOuCriarEditora(dto.getEditora().trim()));

                if (dto.getAutores() != null && !dto.getAutores().isBlank()) {
                    Set<Autor> autores = new HashSet<>();
                    for (String nome : dto.getAutores().split(","))
                        autores.add(autorService.buscarOuCriarAutor(nome.trim()));
                    livro.setAutores(autores);
                }
                livro.setDataPublicacao(DateUtils.parsearDataBR(dto.getDataPublicacao()));

                if (livro.getId() == null)
                    livroService.salvarLivro(livro);
                else
                    livroService.atualizarLivro(livro);

                sucesso++;
            } catch (Exception e) {
                erros.add("Linha " + (i + 1) + ": " + e.getMessage());
            }

        }
        return new ResultadoImportacaoCsvDTO(sucesso, erros);
    }


}
