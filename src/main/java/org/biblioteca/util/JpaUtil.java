package org.biblioteca.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Utilitário para gerenciamento do {@link EntityManager}.
 * Centraliza a criação e o fechamento do
 * {@link EntityManagerFactory}.
 */
public class JpaUtil {
    private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("bibliotecaPU");

    /**
     * Retorna uma nova instância de {@link EntityManager}.
     *
     * @return EntityManager para operações com o banco
     */
    public static EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    /**
     * Fecha o EntityManagerFactory e libera recursos.
     */
    public static void close() {
        if (emf != null && emf.isOpen()) emf.close();
    }
}
