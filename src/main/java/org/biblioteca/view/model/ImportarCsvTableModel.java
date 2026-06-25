package org.biblioteca.view.model;

import org.biblioteca.dto.LivroCsvDTO;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * Modelo de tabela para exibição dos dados do CSV antes da importação.
 */
public class ImportarCsvTableModel extends AbstractTableModel {
    private final String[] colunas = {"Titulo", "ISBN", "Editora", "Autores", "Data da Publicação"};
    private final List<LivroCsvDTO> livroCsvList = new ArrayList<>();

    @Override
    public int getRowCount() {
        return livroCsvList.size();
    }

    @Override
    public int getColumnCount() {
        return colunas.length;
    }

    @Override
    public String getColumnName(int col) {
        return colunas[col];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        LivroCsvDTO l = livroCsvList.get(rowIndex);
        if (columnIndex == 0) return l.getTitulo();
        if (columnIndex == 1) return l.getIsbn();
        if (columnIndex == 2) return l.getEditora();
        if (columnIndex == 3) return l.getAutores();
        if (columnIndex == 4) return l.getDataPublicacao();
        return "";
    }

    public void setLivrosCsv(List<LivroCsvDTO> livroCsvList) {
        this.livroCsvList.clear();
        this.livroCsvList.addAll(livroCsvList);
        fireTableDataChanged();
    }

    public LivroCsvDTO getLivroCsvAt(int row) {
        return livroCsvList.get(row);
    }

    public  List<LivroCsvDTO> getLivrosCsv() {
        return livroCsvList;
    }


}
