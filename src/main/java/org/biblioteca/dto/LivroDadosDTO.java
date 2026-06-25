package org.biblioteca.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO com os dados retornados pela API OpenLibrary para um ISBN.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LivroDadosDTO {
    private String titulo;
    private String isbn;
    private String editora;
    private LocalDate dataPublicacao;
    private List<String> autores;
}
