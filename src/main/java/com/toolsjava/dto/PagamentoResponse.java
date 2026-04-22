package com.toolsjava.dto;

import com.toolsjava.model.Pagamento;

public record PagamentoResponse(TransacaoResponse transacao) {

    public static PagamentoResponse from(Pagamento pagamento) {
        return new PagamentoResponse(TransacaoResponse.from(pagamento));
    }
}
