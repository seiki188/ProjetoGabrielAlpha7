package org.biblioteca.view.dialog;

import lombok.Getter;
import org.biblioteca.dto.LivroDadosDTO;
import org.biblioteca.controller.LivroController;
import org.biblioteca.entity.Autor;
import org.biblioteca.entity.Editora;
import org.biblioteca.entity.Livro;
import org.jdatepicker.JDatePicker;
import org.jdatepicker.UtilDateModel;

import javax.swing.*;
import java.awt.*;
import java.util.Date;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.List;


/**
 * Diálogo modal para inclusão ou edição de um livro.
 * Contém campos para título, ISBN (com busca na OpenLibrary),
 * editora, autores, data de publicação e livros semelhantes.
 */
public class LivroFormDialog extends JDialog {
    private final LivroController controller;

    @Getter
    private boolean salvo = false;
    private Livro livroAtual;

    private JTextField txtTitulo;
    private JTextField txtIsbn;
    private JComboBox<Editora> cbEditora;
    private JList<Autor> listAutores;
    private JDatePicker dataPublicacao;
    private JList<Livro> listSemelhantes;
    private DefaultListModel<Livro> modelSemelhantes;
    private JTextField txtSemelhante;

    /**
     * @param controller controlador para operações de livro, editora e autor
     */
    public LivroFormDialog(LivroController controller) {
        super((Frame) null, "Incluir Livro", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        setMinimumSize(new Dimension(500, 400));
        setLocationRelativeTo(null);

        initComponents();
        carregarEditoras();
        carregarAutores();
    }

    /**
     * @param controller controlador para operações de livro, editora e autor
     * @param livro      livro a ser editado (carrega os campos com os dados existentes)
     */
    public LivroFormDialog(LivroController controller, Livro livro) {
        this(controller);
        this.livroAtual = livro;
        setTitle("Editar Livro");
        txtTitulo.setText(livro.getTitulo());
        txtIsbn.setText(livro.getIsbn() != null ? livro.getIsbn() : "");
        if (livro.getDataPublicacao() != null) {
            UtilDateModel model = (UtilDateModel) dataPublicacao.getModel();
            model.setValue(java.sql.Date.valueOf(livro.getDataPublicacao()));
            model.setSelected(true);
        }

        if (livro.getEditora() != null) cbEditora.setSelectedItem(livro.getEditora());
        selecionarAutores(livro.getAutores());
        if (livro.getLivrosSemelhantes() != null) livro.getLivrosSemelhantes().forEach(modelSemelhantes::addElement);
    }


    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        JPanel campos = new JPanel();
        campos.setLayout(new BoxLayout(campos, BoxLayout.Y_AXIS));
        campos.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        campos.add(criarLinhaTitulo());
        campos.add(criarLinhaIsbn());
        campos.add(criarLinhaDataPublicacao());
        campos.add(criarLinhaEditora());
        campos.add(criarLinhaAutores());
        campos.add(new JSeparator());
        campos.add(criarLinhaSemelhantes());
        add(new JScrollPane(campos), BorderLayout.CENTER);
        add(carregarLinhaBotoes(), BorderLayout.SOUTH);

    }

    private JPanel criarLinhaTitulo() {
        JPanel jp = new JPanel(new FlowLayout(FlowLayout.LEFT));
        jp.add(new JLabel("Título:"));
        jp.add(txtTitulo = new JTextField(30));
        return jp;
    }

    private JPanel criarLinhaIsbn() {
        JPanel jp = new JPanel(new FlowLayout(FlowLayout.LEFT));
        jp.add(new JLabel("ISBN:"));
        jp.add(txtIsbn = new JTextField(15));
        JButton btnBuscarIsbn = new JButton("Buscar por ISBN");
        btnBuscarIsbn.addActionListener(e -> buscarPorIsbn());
        jp.add(btnBuscarIsbn);
        return jp;
    }

    private JPanel criarLinhaDataPublicacao() {
        JPanel jp = new JPanel(new FlowLayout(FlowLayout.LEFT));
        jp.add(new JLabel("Data Publicação:"));
        UtilDateModel modeloData = new UtilDateModel();
        dataPublicacao = new JDatePicker(modeloData);
        jp.add(dataPublicacao);
        return jp;
    }

    private JPanel criarLinhaEditora() {
        JPanel jp = new JPanel(new FlowLayout(FlowLayout.LEFT));
        jp.add(new JLabel("Editora:"));
        cbEditora = new JComboBox<>();
        cbEditora.setPreferredSize(new Dimension(200, 25));
        jp.add(cbEditora);
        return jp;
    }

    private JPanel criarLinhaAutores() {
        JPanel jp = new JPanel(new BorderLayout());
        jp.add(new JLabel("Autores:"), BorderLayout.NORTH);
        listAutores = new JList<>();
        listAutores.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        jp.add(new JScrollPane(listAutores), BorderLayout.CENTER);
        return jp;
    }

    private JPanel criarLinhaSemelhantes() {
        modelSemelhantes = new DefaultListModel<>();
        JPanel jp = new JPanel(new BorderLayout());
        jp.add(new JLabel("Livros Semelhantes:"), BorderLayout.NORTH);
        JPanel addSem = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtSemelhante = new JTextField(20);
        addSem.add(txtSemelhante);
        JButton btnAdicionar = new JButton("Pesquisar");
        btnAdicionar.addActionListener(e -> adicionarSemelhante());
        txtSemelhante.addActionListener(e -> adicionarSemelhante()); // Enter key
        addSem.add(txtSemelhante);
        addSem.add(btnAdicionar);
        jp.add(addSem, BorderLayout.CENTER);

        listSemelhantes = new JList<>(modelSemelhantes);
        jp.add(new JScrollPane(listSemelhantes), BorderLayout.SOUTH);
        return jp;
    }

    private JPanel carregarLinhaBotoes() {
        JPanel jp = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSalvar = new JButton("Salvar");

        btnSalvar.addActionListener(e -> {
            Livro livro = construirLivro();
            Optional<String> erro = livroAtual != null ? controller.atualizar(livro) : controller.salvar(livro);

            if (erro.isPresent()) {
                JOptionPane.showMessageDialog(this, erro.get(), "Erro", JOptionPane.ERROR_MESSAGE);
            } else {
                salvo = true;
                dispose();
            }
        });

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> dispose());

        jp.add(btnSalvar);
        jp.add(btnCancelar);
        return jp;
    }

    private Livro construirLivro() {
        Livro livro = livroAtual != null ? livroAtual : new Livro();
        livro.setTitulo(txtTitulo.getText().trim());
        livro.setIsbn(txtIsbn.getText().trim());
        Date date = ((UtilDateModel) dataPublicacao.getModel()).getValue();
        livro.setDataPublicacao(date != null ? date.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate() : null);
        livro.setEditora((Editora) cbEditora.getSelectedItem());
        livro.setAutores(new HashSet<>(listAutores.getSelectedValuesList()));

        HashSet<Livro> semelhantes = new HashSet<>();
        for (int i = 0; i < modelSemelhantes.size(); i++) {
            semelhantes.add(modelSemelhantes.get(i));
        }
        livro.setLivrosSemelhantes(semelhantes);

        return livro;
    }

    private void carregarEditoras() {
        cbEditora.removeAllItems();
        for (Editora e : controller.listarEditoras()) {
            cbEditora.addItem(e);
        }
    }

    private void carregarAutores() {
        listAutores.setListData(controller.listarAutores().toArray(new Autor[0]));
    }

    private void selecionarAutores(Set<Autor> autoresLivro) {
        ListModel<Autor> model = listAutores.getModel();
        int[] indices = new int[autoresLivro.size()];
        int idx = 0;
        for (int i = 0; i < model.getSize(); i++) {
            if (autoresLivro.contains(model.getElementAt(i))) {
                indices[idx++] = i;
            }
        }
        if (idx > 0) {
            int[] selected = new int[idx];
            System.arraycopy(indices, 0, selected, 0, idx);
            listAutores.setSelectedIndices(selected);
        }
    }

    private void buscarPorIsbn() {
        String isbn = txtIsbn.getText().trim();

        if (isbn.isEmpty()) return;

        if (!isbn.matches("^(?:\\d{10}|\\d{13})$")) {
            JOptionPane.showMessageDialog(this, "ISBN inválido. Use 10 ou 13 dígitos.", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog spinner = new JDialog(this, "Buscando...", true);
        JProgressBar bar = new JProgressBar();
        bar.setIndeterminate(true);
        bar.setPreferredSize(new Dimension(250, 20));
        spinner.add(bar);
        spinner.pack();
        spinner.setLocationRelativeTo(this);

        new SwingWorker<LivroDadosDTO, Void>() {
            @Override
            protected LivroDadosDTO doInBackground() throws Exception {
                return controller.buscarPorIsbn(isbn);
            }

            @Override
            protected void done() {
                spinner.dispose();
                try {
                    preencherCamposIsbn(get());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(LivroFormDialog.this, "Erro: " + (ex.getCause() != null ? ex.getCause().getMessage() : "Erro ao buscar ISBN"), "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();

        spinner.setVisible(true);
    }

    private void preencherCamposIsbn(LivroDadosDTO dados) {
        if (dados == null || dados.getTitulo() == null) {
            JOptionPane.showMessageDialog(this, "ISBN não encontrado");
            return;
        }
        txtTitulo.setText(dados.getTitulo());


        if (dados.getAutores() != null && !dados.getAutores().isEmpty()) {
            HashSet<Autor> autores = new HashSet<>();
            for (String nome : dados.getAutores()) {
                autores.add(controller.buscarOuCriarAutor(nome));
            }
            carregarAutores();
            selecionarAutores(autores);
        }


        if (dados.getEditora() != null) {
            Editora ed = controller.buscarOuCriarEditora(dados.getEditora());
            DefaultComboBoxModel<Editora> model = (DefaultComboBoxModel<Editora>) cbEditora.getModel();
            int idx = model.getIndexOf(ed);
            if (idx < 0) {
                model.addElement(ed);
                idx = model.getSize() - 1;
            }
            cbEditora.setSelectedIndex(idx);
        }
        if (dados.getDataPublicacao() != null) {
            UtilDateModel model = (UtilDateModel) dataPublicacao.getModel();
            model.setValue(java.sql.Date.valueOf(dados.getDataPublicacao()));
            model.setSelected(true);
        }
    }

    private void adicionarSemelhante() {
        String texto = txtSemelhante.getText().trim();
        if (texto.isEmpty()) return;

        List<Livro> resultados = controller.pesquisar(texto);

        if (resultados.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhum livro encontrado");
            return;
        }

        List<Livro> selecionados;
        if (resultados.size() == 1) {
            selecionados = resultados;
        } else {
            // Abre seletor com JList
            JList<Livro> list = new JList<>(new DefaultListModel<>());
            DefaultListModel<Livro> model = (DefaultListModel<Livro>) list.getModel();
            resultados.forEach(model::addElement);
            list.setVisibleRowCount(5);
            int opcao = JOptionPane.showConfirmDialog(this, new JScrollPane(list), "Selecione os livros semelhantes", JOptionPane.OK_CANCEL_OPTION);
            if (opcao != JOptionPane.OK_OPTION) return;

            selecionados = list.getSelectedValuesList();

        }

        for (Livro livro : selecionados) {

            // Validação: não pode ser o próprio livro
            if (livroAtual != null && livroAtual.getId().equals(livro.getId())) {
                JOptionPane.showMessageDialog(this, "Não pode adicionar o próprio livro");
                continue;
            }
            // Validação: não pode ser duplicado
            if (modelSemelhantes.contains(livro)) {
                JOptionPane.showMessageDialog(this, "\"" + livro.getTitulo() + "\" já está na lista");
                continue;
            }
            modelSemelhantes.addElement(livro);
        }
        txtSemelhante.setText("");
    }

}

