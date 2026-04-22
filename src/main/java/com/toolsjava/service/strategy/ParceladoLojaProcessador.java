package com.toolsjava.service.strategy;

import org.springframework.stereotype.Component;

import com.toolsjava.model.Pagamento;
import com.toolsjava.model.StatusTransacao;
import com.toolsjava.model.TipoFormaPagamento;

@Component
public class ParceladoLojaProcessador implements ProcessadorPagamento {

    private static final int MIN_PARCELAS = 2;
    private static final int MAX_PARCELAS = 12;

    @Override
    public TipoFormaPagamento getTipoSuportado() {
        return TipoFormaPagamento.PARCELADO_LOJA;
    }

    @Override
    public StatusTransacao processar(Pagamento pagamento) {
        Integer parcelas = pagamento.getFormaPagamento().getParcelas();
        if (parcelas == null || parcelas < MIN_PARCELAS || parcelas > MAX_PARCELAS) {
            return StatusTransacao.NEGADO;
        }
        return StatusTransacao.AUTORIZADO;
    }
}
