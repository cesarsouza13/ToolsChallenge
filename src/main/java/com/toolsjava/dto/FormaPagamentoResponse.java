package com.toolsjava.dto;

import com.toolsjava.model.FormaPagamento;
import com.toolsjava.model.TipoFormaPagamento;

public record FormaPagamentoResponse(TipoFormaPagamento tipo, Integer parcelas) {

    public static FormaPagamentoResponse from(FormaPagamento formaPagamento) {
        if (formaPagamento == null) {
            return null;
        }
        return new FormaPagamentoResponse(formaPagamento.getTipo(), formaPagamento.getParcelas());
    }
}
