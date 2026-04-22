package com.toolsjava.dto;

import com.toolsjava.model.FormaPagamento;
import com.toolsjava.model.TipoFormaPagamento;

public class FormaPagamentoRequest {

    private TipoFormaPagamento tipo;
    private Integer parcelas;

    public FormaPagamentoRequest() {
    }

    public FormaPagamentoRequest(TipoFormaPagamento tipo, Integer parcelas) {
        this.tipo = tipo;
        this.parcelas = parcelas;
    }

    public TipoFormaPagamento getTipo() {
        return tipo;
    }

    public void setTipo(TipoFormaPagamento tipo) {
        this.tipo = tipo;
    }

    public Integer getParcelas() {
        return parcelas;
    }

    public void setParcelas(Integer parcelas) {
        this.parcelas = parcelas;
    }

    public FormaPagamento toFormaPagamento() {
        return new FormaPagamento(tipo, parcelas);
    }
}
