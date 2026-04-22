package com.toolsjava.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.toolsjava.exception.DadosInvalidosException;
import com.toolsjava.exception.PagamentoNaoEncontradoException;
import com.toolsjava.model.Descricao;
import com.toolsjava.model.Pagamento;
import com.toolsjava.model.StatusTransacao;
import com.toolsjava.model.TipoFormaPagamento;
import com.toolsjava.repository.PagamentoRepository;
import com.toolsjava.service.strategy.ProcessadorPagamento;

@Service
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final Map<TipoFormaPagamento, ProcessadorPagamento> processadoresPorTipo;

    public PagamentoService(PagamentoRepository pagamentoRepository,
                            List<ProcessadorPagamento> processadores) {
        this.pagamentoRepository = pagamentoRepository;
        this.processadoresPorTipo = processadores.stream()
                .collect(Collectors.toMap(ProcessadorPagamento::getTipoSuportado, Function.identity()));
    }

    public Pagamento processar(Pagamento pagamento) {
        if (pagamento.getId() == null || pagamento.getId().isBlank()) {
            throw new DadosInvalidosException("id da transação é obrigatório");
        }
        if (pagamentoRepository.existePorId(pagamento.getId())) {
            throw new DadosInvalidosException(
                    "Já existe um pagamento com o id " + pagamento.getId());
        }
        if (pagamento.getFormaPagamento() == null) {
            throw new DadosInvalidosException("formaPagamento é obrigatorio");
        }
        if (pagamento.getDescricao() == null) {
            throw new DadosInvalidosException("Descrição é obrigatorio");
        }

        TipoFormaPagamento tipo = pagamento.getFormaPagamento().getTipo();
        ProcessadorPagamento processador = processadoresPorTipo.get(tipo);
        if (processador == null) {
            throw new DadosInvalidosException("Tipo de forma de pagamento não suportado: " + tipo);
        }

        StatusTransacao status = processador.processar(pagamento);

        Descricao descricao = pagamento.getDescricao();
        descricao.setNsu(gerarNsu());
        descricao.setStatus(status);
        if (status == StatusTransacao.AUTORIZADO) {
            descricao.setCodigoAutorizacao(gerarCodigoAutorizacao());
        }

        return pagamentoRepository.salvar(pagamento);
    }

    public Collection<Pagamento> listarTodos() {
        return pagamentoRepository.listarTodos();
    }

    public Pagamento buscarPorId(String id) {
        return pagamentoRepository.buscarPorId(id)
                .orElseThrow(() -> new PagamentoNaoEncontradoException(id));
    }

    public Pagamento estornar(String id) {
        Pagamento pagamento = buscarPorId(id);
        StatusTransacao statusAtual = pagamento.getDescricao().getStatus();

        if (statusAtual == StatusTransacao.CANCELADO) {
            return pagamento;
        }
        if (statusAtual == StatusTransacao.NEGADO) {
            throw new DadosInvalidosException(
                    "Não é possível estornar um pagamento com status NEGADO");
        }

        pagamento.getDescricao().setStatus(StatusTransacao.CANCELADO);
        return pagamentoRepository.salvar(pagamento);
    }

    private String gerarNsu() {
        return String.valueOf(ThreadLocalRandom.current().nextLong(1_000_000_000L, 9_999_999_999L));
    }

    private String gerarCodigoAutorizacao() {
        return String.valueOf(ThreadLocalRandom.current().nextLong(100_000_000L, 999_999_999L));
    }
}
