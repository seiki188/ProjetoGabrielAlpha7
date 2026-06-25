package org.biblioteca.view.panel;

import org.biblioteca.controller.LivroController;
import org.biblioteca.entity.Livro;
import org.biblioteca.view.dialog.LivroFormDialog;
import org.biblioteca.view.model.LivroTableModel;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Optional;

/**
 * Painel de listagem e gerenciamento de livros.
 * No modo de pesquisa ({@code readOnly = true}) oculta os botões de ação.
 */
public class LivroPanel extends JPanel {

    private final LivroController livroController;

    private JTable table;
    private LivroTableModel tableModel;
    private boolean readOnly = false;

    public LivroPanel(LivroController controller) {
        this(controller, false);
    }
    public LivroPanel(LivroController controller, boolean readOnly) {
        this.livroController = controller;
        this.readOnly = readOnly;
        initComponents();
        carregarTabela();
    }


    private void initComponents() {
        setLayout(new BorderLayout(8, 8));


        add(criarLinhaTopo(), BorderLayout.NORTH);
        add(criarTableLivros(), BorderLayout.CENTER);
        if(!readOnly)
            add(criarLinhaBotoes(), BorderLayout.SOUTH);
    }

    private JPanel criarLinhaTopo() {
        JTextField txtPesquisa = new JTextField(20);
        JButton btnPesquisar = new JButton("Pesquisar");
        btnPesquisar.addActionListener(e -> pesquisar(txtPesquisa.getText()));
        txtPesquisa.addActionListener(e -> pesquisar(txtPesquisa.getText()));

        JPanel jp = new JPanel(new FlowLayout(FlowLayout.LEFT));
        jp.add(new JLabel("Pesquisar: "));
        jp.add(txtPesquisa);
        jp.add(btnPesquisar);
        return jp;
    }

    private JScrollPane criarTableLivros() {
        tableModel = new LivroTableModel();
        table = new JTable(tableModel);
        return new JScrollPane(table);
    }

    private JPanel criarLinhaBotoes() {
        JPanel jp = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        JButton btnIncluir = new JButton("Incluir");
        JButton btnEditar = new JButton("Editar");
        JButton btnExcluir = new JButton("Excluir");

        btnIncluir.addActionListener(e -> {
            LivroFormDialog dialog = new LivroFormDialog(livroController);
            dialog.setVisible(true);
            if (dialog.isSalvo()) {
                carregarTabela();
            }
        });

        btnEditar.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Selecione um livro");
                return;
            }
            Long id = tableModel.getLivroAt(row).getId();
            Optional<Livro> completo = livroController.buscarPorId(id);
            if (completo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Livro não encontrado");
                return;
            }
            LivroFormDialog dialog = new LivroFormDialog(livroController, completo.get());
            dialog.setVisible(true);
            if (dialog.isSalvo()) {
                carregarTabela();
            }
        });

        btnExcluir.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Selecione um livro");
                return;
            }

            Livro livro = tableModel.getLivroAt(row);
            int confirma = JOptionPane.showConfirmDialog(
                    this,
                    "Excluir \"" + livro.getTitulo() + "\"?",
                    "Confirmar Exclusão",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (confirma != JOptionPane.YES_OPTION) return;

            Optional<String> erro = livroController.excluir(livro.getId());
            if (erro.isPresent()) {
                JOptionPane.showMessageDialog(this, erro.get(), "Erro", JOptionPane.ERROR_MESSAGE);
            } else {
                carregarTabela();
            }
        });

        jp.add(btnIncluir);
        jp.add(btnEditar);
        jp.add(btnExcluir);
        return jp;
    }

    public void carregarTabela() {
        List<Livro> livros = livroController.listarTodos();
        tableModel.setLivros(livros);
    }

    private void pesquisar(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            carregarTabela();
        } else {
            List<Livro> livros = livroController.pesquisar(filtro);
            tableModel.setLivros(livros);
        }
    }

}
