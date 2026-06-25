package org.biblioteca.exception;

import lombok.Getter;

/**
 * Exceção lançada em falhas de comunicação com APIs externas.
 * Contém o nome do serviço e o código HTTP de resposta (quando disponível).
 */
@Getter
public class IntegracaoException extends RuntimeException {
    private final String servico;
    private final Integer statusCode;

    public IntegracaoException(String servico, String mensagem) {
        super(mensagem);
        this.servico = servico;
        this.statusCode = null;
    }

    public IntegracaoException(String servico, String mensagem, Throwable cause) {
        super(mensagem, cause);
        this.servico = servico;
        this.statusCode = null;
    }

    public IntegracaoException(String servico, int statusCode, String mensagem) {
        super(mensagem);
        this.servico = servico;
        this.statusCode = statusCode;
    }
}
