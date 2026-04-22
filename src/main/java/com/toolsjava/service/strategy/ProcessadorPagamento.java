package com.toolsjava.service.strategy;

import com.toolsjava.model.Pagamento;
import com.toolsjava.model.StatusTransacao;
import com.toolsjava.model.TipoFormaPagamento;

public interface ProcessadorPagamento {

    TipoFormaPagamento getTipoSuportado();

    StatusTransacao processar(Pagamento pagamento);
}
