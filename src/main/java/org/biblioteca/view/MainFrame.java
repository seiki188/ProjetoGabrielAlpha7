package org.biblioteca.view;

import org.biblioteca.controller.CsvController;
import org.biblioteca.controller.LivroController;
import org.biblioteca.view.panel.ImportarCsvPanel;
import org.biblioteca.view.panel.LivroPanel;

import javax.swing.*;
import java.awt.*;

/**
 * Janela principal da aplicação.
 * Gerencia a navegação entre os painéis via {@link CardLayout}
 * e fornece barra de ferramentas para acesso às funcionalidades.
 */
public class MainFrame extends JFrame {

    private final LivroController livroController;
    private final CsvController csvController;
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private LivroPanel livroPanel;
    private LivroPanel pesquisarPanel;

    /**
     * @param livroController controlador de operações de livro
     * @param csvController    controlador de importação CSV
     */
    public MainFrame(LivroController livroController, CsvController csvController) {
        setTitle("Sistema Biblioteca");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        this.livroController = livroController;
        this.csvController = csvController;
        initComponents();
    }

    private void initComponents() {
        cardLayout = new CardLayout();

        add(criarToolBar(), BorderLayout.NORTH);
        add(criarPanels(), BorderLayout.CENTER);
    }

    private JToolBar criarToolBar() {
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        JButton btnLivros = new JButton("Cadastro de Livros");
        JButton btnPesquisar = new JButton("Pesquisar");
        JButton btnImportar = new JButton("Importar CSV");

        btnLivros.addActionListener(e -> {
                livroPanel.carregarTabela();
                cardLayout.show(contentPanel, "livroPanel");
        });
        btnPesquisar.addActionListener(e -> {
            pesquisarPanel.carregarTabela();
            cardLayout.show(contentPanel, "pesquisaLivroPanel");
        });
        btnImportar.addActionListener(e -> cardLayout.show(contentPanel, "importarCSVPanel"));

        toolbar.add(btnLivros);
        toolbar.add(btnPesquisar);
        toolbar.add(btnImportar);
        return toolbar;
    }

    private JPanel criarPanels() {
        contentPanel = new JPanel(cardLayout);
        livroPanel = new LivroPanel(livroController);
        pesquisarPanel = new LivroPanel(livroController, true);

        contentPanel.add(livroPanel, "livroPanel");
        contentPanel.add(pesquisarPanel, "pesquisaLivroPanel");
        contentPanel.add(new ImportarCsvPanel(csvController), "importarCSVPanel");


        return contentPanel;
    }


}
