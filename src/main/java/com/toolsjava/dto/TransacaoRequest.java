package com.toolsjava.dto;

import com.toolsjava.model.Descricao;
import com.toolsjava.model.FormaPagamento;
import com.toolsjava.model.Pagamento;

public class TransacaoRequest {

    private String cartao;
    private String id;
    private DescricaoRequest descricao;
    private FormaPagamentoRequest formaPagamento;

    public TransacaoRequest() {
    }

    public TransacaoRequest(String cartao, String id,
                            DescricaoRequest descricao,
                            FormaPagamentoRequest formaPagamento) {
        this.cartao = cartao;
        this.id = id;
        this.descricao = descricao;
        this.formaPagamento = formaPagamento;
    }

    public String getCartao() {
        return cartao;
    }

    public void setCartao(String cartao) {
        this.cartao = cartao;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public DescricaoRequest getDescricao() {
        return descricao;
    }

    public void setDescricao(DescricaoRequest descricao) {
        this.descricao = descricao;
    }

    public FormaPagamentoRequest getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(FormaPagamentoRequest formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public Pagamento toPagamento() {
        Descricao descricaoModel = descricao != null ? descricao.toDescricao() : null;
        FormaPagamento formaModel = formaPagamento != null ? formaPagamento.toFormaPagamento() : null;
        return new Pagamento(cartao, id, descricaoModel, formaModel);
    }
}
