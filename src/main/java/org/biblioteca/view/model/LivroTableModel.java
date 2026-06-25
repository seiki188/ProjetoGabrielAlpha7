package org.biblioteca.view.model;

import org.biblioteca.entity.Autor;
import org.biblioteca.entity.Livro;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Modelo de tabela para exibição de {@link Livro} em um componente {@link JTable}.
 * <p>
 * Adapta a lista de entidades para as colunas exibidas na interface:
 * Título, ISBN, Editora, Autores e Data de Publicação.
 * </p>
 */
public class LivroTableModel extends AbstractTableModel {

    private final String[] colunas = {"Título", "ISBN", "Editora", "Autores", "Data da Publicação"};
    private final List<Livro> livroList = new ArrayList<>();

    @Override
    public int getRowCount() {
        return livroList.size();
    }

    @Override
    public int getColumnCount() {
        return colunas.length;
    }

    @Override
    public String getColumnName(int col) {
        return colunas[col];
    }

    /**
     * Retorna o valor de uma célula da tabela na posição informada.
     *
     * @param rowIndex    índice da linha
     * @param columnIndex índice da coluna (0=Título, 1=ISBN, 2=Editora, 3=Autores, 4=Data)
     * @return valor formatado para exibição na célula
     */
    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Livro l = livroList.get(rowIndex);
        if (columnIndex == 0)
            return l.getTitulo();
        if (columnIndex == 1)
            return l.getIsbn();
        if (columnIndex == 2)
            return l.getEditora() != null ? l.getEditora().getNome() : "";
        if (columnIndex == 3)
            return l.getAutores().stream().map(Autor::getNome).collect(Collectors.joining(", "));
        if (columnIndex == 4)
            return l.getDataPublicacao() != null ? l.getDataPublicacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "";
        return "";
    }

    /**
     * Substitui a listagem exibida e notifica a tabela para atualizar.
     *
     * @param livroList nova lista de livros
     */
    public void setLivros(List<Livro> livroList) {
        this.livroList.clear();
        this.livroList.addAll(livroList);
        fireTableDataChanged();
    }

    /**
     * Retorna o livro na posição informada.
     *
     * @param row índice da linha
     * @return livro correspondente
     */
    public Livro getLivroAt(int row) {
        return livroList.get(row);
    }

}
