package org.biblioteca.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO que representa uma linha do arquivo CSV de importação.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LivroCsvDTO {
    private String titulo;
    private String isbn;
    private String editora;
    private String autores;
    private String dataPublicacao;
}
