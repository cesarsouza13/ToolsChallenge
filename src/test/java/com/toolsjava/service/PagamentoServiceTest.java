package com.toolsjava.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.toolsjava.exception.DadosInvalidosException;
import com.toolsjava.exception.PagamentoNaoEncontradoException;
import com.toolsjava.model.Descricao;
import com.toolsjava.model.FormaPagamento;
import com.toolsjava.model.Pagamento;
import com.toolsjava.model.StatusTransacao;
import com.toolsjava.model.TipoFormaPagamento;
import com.toolsjava.repository.PagamentoRepository;
import com.toolsjava.service.strategy.AvistaProcessador;
import com.toolsjava.service.strategy.ParceladoEmissorProcessador;
import com.toolsjava.service.strategy.ParceladoLojaProcessador;
import com.toolsjava.service.strategy.ProcessadorPagamento;

@ExtendWith(MockitoExtension.class)
class PagamentoServiceTest {

    @Mock
    private PagamentoRepository repository;

    private PagamentoService service;

    @BeforeEach
    void setUp() {
        List<ProcessadorPagamento> processadores = List.of(
                new AvistaProcessador(),
                new ParceladoLojaProcessador(),
                new ParceladoEmissorProcessador()
        );
        service = new PagamentoService(repository, processadores);
    }

    @Test
    void processar_comIdNulo_deveLancarExcecao() {
        Pagamento pagamento = pagamentoValido();
        pagamento.setId(null);

        assertThatThrownBy(() -> service.processar(pagamento))
                .isInstanceOf(DadosInvalidosException.class)
                .hasMessageContaining("id");

        verify(repository, never()).salvar(any());
    }

    @Test
    void processar_comIdVazio_deveLancarExcecao() {
        Pagamento pagamento = pagamentoValido();
        pagamento.setId("   ");

        assertThatThrownBy(() -> service.processar(pagamento))
                .isInstanceOf(DadosInvalidosException.class)
                .hasMessageContaining("id");
    }

    @Test
    void processar_comIdJaExistente_deveLancarExcecao() {
        Pagamento pagamento = pagamentoValido();
        when(repository.existePorId("id-1")).thenReturn(true);

        assertThatThrownBy(() -> service.processar(pagamento))
                .isInstanceOf(DadosInvalidosException.class)
                .hasMessageContaining("Já existe");

        verify(repository, never()).salvar(any());
    }

    @Test
    void processar_semFormaPagamento_deveLancarExcecao() {
        Pagamento pagamento = pagamentoValido();
        pagamento.setFormaPagamento(null);
        when(repository.existePorId(anyString())).thenReturn(false);

        assertThatThrownBy(() -> service.processar(pagamento))
                .isInstanceOf(DadosInvalidosException.class)
                .hasMessageContaining("formaPagamento");
    }

    @Test
    void processar_semDescricao_deveLancarExcecao() {
        Pagamento pagamento = pagamentoValido();
        pagamento.setDescricao(null);
        when(repository.existePorId(anyString())).thenReturn(false);

        assertThatThrownBy(() -> service.processar(pagamento))
                .isInstanceOf(DadosInvalidosException.class)
                .hasMessageContaining("Descrição");
    }

    @Test
    void processar_avistaComParcelasValidas_deveAutorizarEPreencherCodigoAutorizacao() {
        Pagamento pagamento = pagamentoValido();
        when(repository.existePorId(anyString())).thenReturn(false);
        when(repository.salvar(any())).thenAnswer(i -> i.getArgument(0));

        Pagamento processado = service.processar(pagamento);

        assertThat(processado.getDescricao().getStatus()).isEqualTo(StatusTransacao.AUTORIZADO);
        assertThat(processado.getDescricao().getNsu()).isNotBlank();
        assertThat(processado.getDescricao().getCodigoAutorizacao()).isNotBlank();
    }

    @Test
    void processar_avistaComParcelasInvalidas_deveNegarESemCodigoAutorizacao() {
        Pagamento pagamento = pagamentoValido();
        pagamento.getFormaPagamento().setParcelas(3);
        when(repository.existePorId(anyString())).thenReturn(false);
        when(repository.salvar(any())).thenAnswer(i -> i.getArgument(0));

        Pagamento processado = service.processar(pagamento);

        assertThat(processado.getDescricao().getStatus()).isEqualTo(StatusTransacao.NEGADO);
        assertThat(processado.getDescricao().getNsu()).isNotBlank();
        assertThat(processado.getDescricao().getCodigoAutorizacao()).isNull();
    }

    @Test
    void buscarPorId_quandoNaoExiste_deveLancarExcecao() {
        when(repository.buscarPorId("id-desconhecido")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId("id-desconhecido"))
                .isInstanceOf(PagamentoNaoEncontradoException.class)
                .hasMessageContaining("id-desconhecido");
    }

    @Test
    void buscarPorId_quandoExiste_deveRetornarPagamento() {
        Pagamento pagamento = pagamentoAutorizado();
        when(repository.buscarPorId("id-1")).thenReturn(Optional.of(pagamento));

        Pagamento encontrado = service.buscarPorId("id-1");

        assertThat(encontrado).isSameAs(pagamento);
    }

    @Test
    void estornar_pagamentoAutorizado_deveAlterarStatusParaCancelado() {
        Pagamento pagamento = pagamentoAutorizado();
        when(repository.buscarPorId("id-1")).thenReturn(Optional.of(pagamento));
        when(repository.salvar(any())).thenAnswer(i -> i.getArgument(0));

        Pagamento estornado = service.estornar("id-1");

        assertThat(estornado.getDescricao().getStatus()).isEqualTo(StatusTransacao.CANCELADO);
        verify(repository).salvar(pagamento);
    }

    @Test
    void estornar_pagamentoJaCancelado_deveSerIdempotente() {
        Pagamento pagamento = pagamentoAutorizado();
        pagamento.getDescricao().setStatus(StatusTransacao.CANCELADO);
        when(repository.buscarPorId("id-1")).thenReturn(Optional.of(pagamento));

        Pagamento resultado = service.estornar("id-1");

        assertThat(resultado.getDescricao().getStatus()).isEqualTo(StatusTransacao.CANCELADO);
        verify(repository, never()).salvar(any());
    }

    @Test
    void estornar_pagamentoNegado_deveLancarExcecao() {
        Pagamento pagamento = pagamentoAutorizado();
        pagamento.getDescricao().setStatus(StatusTransacao.NEGADO);
        when(repository.buscarPorId("id-1")).thenReturn(Optional.of(pagamento));

        assertThatThrownBy(() -> service.estornar("id-1"))
                .isInstanceOf(DadosInvalidosException.class)
                .hasMessageContaining("NEGADO");

        verify(repository, never()).salvar(any());
    }

    private Pagamento pagamentoValido() {
        Descricao descricao = new Descricao(
                new BigDecimal("500.50"),
                LocalDateTime.of(2021, 5, 1, 18, 30),
                "PetShop Mundo cão",
                null, null, null);
        FormaPagamento forma = new FormaPagamento(TipoFormaPagamento.AVISTA, 1);
        return new Pagamento("4444********1234", "id-1", descricao, forma);
    }

    private Pagamento pagamentoAutorizado() {
        Pagamento pagamento = pagamentoValido();
        pagamento.getDescricao().setStatus(StatusTransacao.AUTORIZADO);
        pagamento.getDescricao().setNsu("1234567890");
        pagamento.getDescricao().setCodigoAutorizacao("147258369");
        return pagamento;
    }
}
