package org.biblioteca.exception;

import lombok.Getter;

/**
 * Exceção lançada ao tentar cadastrar um ISBN que já existe para outro livro.
 */
@Getter
public class IsbnDuplicadoException extends RuntimeException {
    private final String isbn;

    public IsbnDuplicadoException(String isbn) {
        super("ISBN \"" + isbn + "\" já cadastrado para outro livro");
        this.isbn = isbn;
    }
}
