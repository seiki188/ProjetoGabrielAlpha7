package org.biblioteca;

import jakarta.persistence.EntityManager;
import org.biblioteca.controller.CsvController;
import org.biblioteca.controller.LivroController;
import org.biblioteca.integration.OpenLibraryService;

import org.biblioteca.service.AutorService;
import org.biblioteca.service.EditoraService;
import org.biblioteca.service.ImportacaoService;
import org.biblioteca.service.LivroService;
import org.biblioteca.util.JpaUtil;
import org.biblioteca.view.MainFrame;

import javax.swing.*;


/**
 * Ponto de entrada da aplicação.
 * Inicializa o {@link EntityManager}, as camadas de serviço e controle
 * e exibe a interface gráfica ({@link MainFrame}).
 */
public class Main {
    /**
     * @param args argumentos da linha de comando (não utilizados)
     */
    public static void main(String[] args) {
        EntityManager em = JpaUtil.getEntityManager();

        LivroService livroService = new LivroService(em);
        EditoraService editoraService = new EditoraService(em);
        AutorService autorService = new AutorService(em);
        ImportacaoService importacaoService = new ImportacaoService(livroService, autorService, editoraService);
        OpenLibraryService openLibraryService = new OpenLibraryService();

        LivroController livroController = new LivroController(livroService, editoraService, autorService, openLibraryService);
        CsvController csvController = new CsvController(importacaoService);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (em.isOpen()) em.close();
            JpaUtil.close();
        }));

        SwingUtilities.invokeLater(() -> {
            new MainFrame(livroController, csvController).setVisible(true);
        });
    }
}
