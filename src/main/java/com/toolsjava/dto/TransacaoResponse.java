package com.toolsjava.dto;

import com.toolsjava.model.Pagamento;

public record TransacaoResponse(
        String cartao,
        String id,
        DescricaoResponse descricao,
        FormaPagamentoResponse formaPagamento
) {

    public static TransacaoResponse from(Pagamento pagamento) {
        return new TransacaoResponse(
                pagamento.getCartao(),
                pagamento.getId(),
                DescricaoResponse.from(pagamento.getDescricao()),
                FormaPagamentoResponse.from(pagamento.getFormaPagamento())
        );
    }
}
