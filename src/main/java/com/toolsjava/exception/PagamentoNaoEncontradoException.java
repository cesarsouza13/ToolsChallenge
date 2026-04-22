package com.toolsjava.exception;

public class PagamentoNaoEncontradoException extends RuntimeException {

    public PagamentoNaoEncontradoException(String id) {
        super("Pagamento não encontrado para o id: " + id);
    }
}
