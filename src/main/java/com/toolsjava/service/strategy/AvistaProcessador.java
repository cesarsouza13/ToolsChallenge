package com.toolsjava.service.strategy;

import org.springframework.stereotype.Component;

import com.toolsjava.model.Pagamento;
import com.toolsjava.model.StatusTransacao;
import com.toolsjava.model.TipoFormaPagamento;

@Component
public class AvistaProcessador implements ProcessadorPagamento {

    @Override
    public TipoFormaPagamento getTipoSuportado() {
        return TipoFormaPagamento.AVISTA;
    }

    @Override
    public StatusTransacao processar(Pagamento pagamento) {
        Integer parcelas = pagamento.getFormaPagamento().getParcelas();
        if (parcelas == null || parcelas != 1) {
            return StatusTransacao.NEGADO;
        }
        return StatusTransacao.AUTORIZADO;
    }
}
