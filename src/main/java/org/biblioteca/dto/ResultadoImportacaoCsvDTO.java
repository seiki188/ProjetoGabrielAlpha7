package org.biblioteca.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * DTO com o resultado da operação de importação CSV.
 */
@Data
@AllArgsConstructor
public class ResultadoImportacaoCsvDTO {
    private int sucesso;
    private List<String> erros;
}
