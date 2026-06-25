package org.biblioteca.controller;

import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.biblioteca.dto.LivroCsvDTO;
import org.biblioteca.dto.ResultadoImportacaoCsvDTO;
import org.biblioteca.service.ImportacaoService;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador para importação de arquivos CSV.
 * Faz o parsing do arquivo e delega a importação ao {@link ImportacaoService}.
 */
@RequiredArgsConstructor
public class CsvController {
    private final ImportacaoService importacaoService;

    /**
     * Faz o parsing de um arquivo CSV delimitado por ponto e vírgula.
     * O cabeçalho deve conter as colunas: Titulo;ISBN;Editora;Data;Autores
     *
     * @param arquivo arquivo CSV
     * @return lista de DTOs com os dados de cada linha
     * @throws IOException se houver erro de leitura
     */
    public List<LivroCsvDTO> parseCsv(File arquivo) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(arquivo.toPath(), StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT.builder()
                     .setDelimiter(';')
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .build()
                     .parse(reader)) {

            List<LivroCsvDTO> linhas = new ArrayList<>();

            for (CSVRecord record : parser) {
                LivroCsvDTO dto = new LivroCsvDTO();
                dto.setTitulo(record.get("Titulo"));
                dto.setIsbn(getOptional(record, "ISBN"));
                dto.setEditora(getOptional(record, "Editora"));
                dto.setAutores(getOptional(record, "Autores"));
                dto.setDataPublicacao(getOptional(record, "Data"));
                linhas.add(dto);
            }
            return linhas;
        }
    }

    private String getOptional(CSVRecord record, String coluna) {
        try {
            String valor = record.get(coluna);
            return valor != null && !valor.isBlank() ? valor.trim() : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * @param livros dados a serem importados
     * @return resultado da importação
     */
    public ResultadoImportacaoCsvDTO importar(List<LivroCsvDTO> livros) {
        return importacaoService.importar(livros);
    }


}
