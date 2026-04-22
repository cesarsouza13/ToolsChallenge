package com.toolsjava.model;

public class FormaPagamento {

    private TipoFormaPagamento tipo;
    private Integer parcelas;

    public FormaPagamento() {
    }

    public FormaPagamento(TipoFormaPagamento tipo, Integer parcelas) {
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
}
