package com.toolsjava.model;

public class Pagamento {

    private String cartao;
    private String id;
    private Descricao descricao;
    private FormaPagamento formaPagamento;

    public Pagamento() {
    }

    public Pagamento(String cartao, String id, Descricao descricao, FormaPagamento formaPagamento) {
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

    public Descricao getDescricao() {
        return descricao;
    }

    public void setDescricao(Descricao descricao) {
        this.descricao = descricao;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(FormaPagamento formaPagamento) {
        this.formaPagamento = formaPagamento;
    }
}
