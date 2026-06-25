package org.biblioteca.view.panel;

import org.biblioteca.controller.CsvController;
import org.biblioteca.dto.LivroCsvDTO;
import org.biblioteca.dto.ResultadoImportacaoCsvDTO;
import org.biblioteca.view.model.ImportarCsvTableModel;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Painel de importação de livros a partir de arquivo CSV.
 * Permite selecionar o arquivo, visualizar os dados e confirmar a importação.
 */
public class ImportarCsvPanel extends JPanel {
    private final CsvController controller;
    private JTable table;
    private ImportarCsvTableModel tableModel;
    private File arquivoSelecionado;
    private JLabel lblArquivo;
    private JLabel lblLinhas;

    public ImportarCsvPanel(CsvController csvController) {
        this.controller = csvController;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        add(criarTopo(), BorderLayout.NORTH);
        add(criarTabela(), BorderLayout.CENTER);
        add(criarRodape(), BorderLayout.SOUTH);
    }

    private JPanel criarTopo() {
        JPanel jp = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JButton btnSelecionar = new JButton("Selecionar Arquivo");
        JButton btnModelo = new JButton("Baixar Modelo CSV");
        lblArquivo = new JLabel("Nenhum arquivo selecionado");
        lblArquivo.setForeground(Color.GRAY);

        btnSelecionar.addActionListener(e -> selecionarArquivo());
        btnModelo.addActionListener(e -> baixarModelo());


        jp.add(btnSelecionar);
        jp.add(lblArquivo);
        jp.add(btnModelo);
        return jp;

    }

    private void baixarModelo() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("modelo_livro_importacao.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
            return;

        try (BufferedWriter writer = Files.newBufferedWriter(chooser.getSelectedFile().toPath(), StandardCharsets.UTF_8)) {
            writer.write("Titulo;ISBN;Editora;Data;Autores");
            writer.newLine();
            writer.write("Clean Code;9780132350884;Prentice Hall;01/08/2008;Robert C. Martin");
            writer.newLine();
            writer.write("O Hobbit;;HarperCollins;10/07/2019;J.R.R. Tolkien");
            writer.newLine();
            JOptionPane.showMessageDialog(this, "Modelo salvo com sucesso!");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void selecionarArquivo() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("CSV (*.csv)", "csv"));

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        arquivoSelecionado = chooser.getSelectedFile();
        lblArquivo.setText(arquivoSelecionado.getAbsolutePath());
        lblArquivo.setForeground(Color.BLACK);

        try {
            List<LivroCsvDTO> linhas = controller.parseCsv(arquivoSelecionado);
            tableModel.setLivrosCsv(linhas);
            lblLinhas.setText("Linhas: " + linhas.size());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao ler CSV: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JScrollPane criarTabela() {
        tableModel = new ImportarCsvTableModel();
        table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        return new JScrollPane(table);
    }

    private JPanel criarRodape() {
        JPanel jp = new JPanel(new BorderLayout());

        lblLinhas = new JLabel("Linhas: 0");
        jp.add(lblLinhas, BorderLayout.WEST);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));

        JButton btnImportar = new JButton("Importar");
        btnImportar.addActionListener(e -> importar());


        JButton btnLimpar = new JButton("Limpar");
        btnLimpar.addActionListener(e -> limpar());
        botoes.add(btnImportar);
        botoes.add(btnLimpar);
        jp.add(botoes, BorderLayout.EAST);

        return jp;
    }

    private void importar() {
        if (tableModel.getRowCount() == 0)
            return;

        int confirma = JOptionPane.showConfirmDialog(this,
                "Importar " + tableModel.getRowCount() + " livros?",
                "Confirmar Importação", JOptionPane.YES_NO_OPTION);

        if (confirma != JOptionPane.YES_OPTION)
            return;

        ResultadoImportacaoCsvDTO resultado = controller.importar(tableModel.getLivrosCsv());
        String msg = resultado.getSucesso() + " livros importados.";
        if (!resultado.getErros().isEmpty()) {
            msg += "\nErros:\n- " + String.join("\n- ", resultado.getErros());
        }

        if (resultado.getSucesso() > 0)
            limpar();

        JOptionPane.showMessageDialog(this, msg);

    }

    private void limpar() {
        tableModel.setLivrosCsv(new ArrayList<>());
        lblLinhas.setText("Linhas: 0");
        lblArquivo.setText("Nenhum arquivo selecionado");
        lblArquivo.setForeground(Color.GRAY);
        arquivoSelecionado = null;
    }
}
