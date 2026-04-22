package com.toolsjava.service.strategy;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.toolsjava.model.Descricao;
import com.toolsjava.model.FormaPagamento;
import com.toolsjava.model.Pagamento;
import com.toolsjava.model.StatusTransacao;
import com.toolsjava.model.TipoFormaPagamento;

class ParceladoEmissorProcessadorTest {

    private final ParceladoEmissorProcessador processador = new ParceladoEmissorProcessador();

    @Test
    void getTipoSuportado_deveRetornarParceladoEmissor() {
        assertThat(processador.getTipoSuportado()).isEqualTo(TipoFormaPagamento.PARCELADO_EMISSOR);
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 10, 18})
    void processar_comParcelasDentroDoIntervalo_deveAutorizar(int parcelas) {
        Pagamento pagamento = pagamentoCom(parcelas);

        StatusTransacao status = processador.processar(pagamento);

        assertThat(status).isEqualTo(StatusTransacao.AUTORIZADO);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 19, 24})
    void processar_comParcelasForaDoIntervalo_deveNegar(int parcelas) {
        Pagamento pagamento = pagamentoCom(parcelas);

        StatusTransacao status = processador.processar(pagamento);

        assertThat(status).isEqualTo(StatusTransacao.NEGADO);
    }

    @Test
    void processar_comParcelasNulas_deveNegar() {
        Pagamento pagamento = pagamentoCom(null);

        StatusTransacao status = processador.processar(pagamento);

        assertThat(status).isEqualTo(StatusTransacao.NEGADO);
    }

    private Pagamento pagamentoCom(Integer parcelas) {
        FormaPagamento forma = new FormaPagamento(TipoFormaPagamento.PARCELADO_EMISSOR, parcelas);
        return new Pagamento("4444********1234", "id-1", new Descricao(), forma);
    }
}
