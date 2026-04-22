package com.toolsjava.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.toolsjava.exception.DadosInvalidosException;
import com.toolsjava.exception.PagamentoNaoEncontradoException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.toolsjava.model.Descricao;
import com.toolsjava.model.FormaPagamento;
import com.toolsjava.model.Pagamento;
import com.toolsjava.model.StatusTransacao;
import com.toolsjava.model.TipoFormaPagamento;
import com.toolsjava.service.PagamentoService;

@WebMvcTest(PagamentoController.class)
class PagamentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PagamentoService pagamentoService;

    private static final String REQUEST_BODY = """
            {
              "transacao": {
                "cartao": "4444********1234",
                "id": "100023568900001",
                "descricao": {
                  "valor": "500.50",
                  "dataHora": "01/05/2021 18:30:00",
                  "estabelecimento": "PetShop Mundo cão"
                },
                "formaPagamento": {
                  "tipo": "AVISTA",
                  "parcelas": "1"
                }
              }
            }
            """;

    @Test
    void postPagamento_deveRetornar201ComRespostaEnvelopadaEmTransacao() throws Exception {
        when(pagamentoService.processar(any())).thenReturn(pagamentoAutorizado());

        mockMvc.perform(post("/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transacao.id").value("100023568900001"))
                .andExpect(jsonPath("$.transacao.descricao.status").value("AUTORIZADO"))
                .andExpect(jsonPath("$.transacao.formaPagamento.tipo").value("AVISTA"));
    }

    @Test
    void getTodos_semPagamentos_deveRetornar204() throws Exception {
        when(pagamentoService.listarTodos()).thenReturn(List.of());

        mockMvc.perform(get("/pagamentos"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getTodos_comPagamentos_deveRetornar200ComLista() throws Exception {
        when(pagamentoService.listarTodos()).thenReturn(List.of(pagamentoAutorizado()));

        mockMvc.perform(get("/pagamentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].transacao.id").value("100023568900001"));
    }

    @Test
    void getPorId_deveRetornar200() throws Exception {
        when(pagamentoService.buscarPorId("100023568900001")).thenReturn(pagamentoAutorizado());

        mockMvc.perform(get("/pagamentos/100023568900001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transacao.descricao.status").value("AUTORIZADO"));
    }

    @Test
    void getPorId_quandoNaoExiste_deveRetornar404() throws Exception {
        when(pagamentoService.buscarPorId("999"))
                .thenThrow(new PagamentoNaoEncontradoException("999"));

        mockMvc.perform(get("/pagamentos/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value(
                        org.hamcrest.Matchers.containsString("999")));
    }

    @Test
    void postPagamento_comDadosInvalidos_deveRetornar400() throws Exception {
        when(pagamentoService.processar(any()))
                .thenThrow(new DadosInvalidosException("id da transação é obrigatório"));

        mockMvc.perform(post("/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_BODY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value(
                        org.hamcrest.Matchers.containsString("id")));
    }

    @Test
    void estornar_deveRetornar200ComStatusCancelado() throws Exception {
        Pagamento cancelado = pagamentoAutorizado();
        cancelado.getDescricao().setStatus(StatusTransacao.CANCELADO);
        when(pagamentoService.estornar(eq("100023568900001"))).thenReturn(cancelado);

        mockMvc.perform(post("/pagamentos/100023568900001/estorno"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transacao.descricao.status").value("CANCELADO"));
    }

    private Pagamento pagamentoAutorizado() {
        Descricao descricao = new Descricao(
                new BigDecimal("500.50"),
                LocalDateTime.of(2021, 5, 1, 18, 30),
                "PetShop Mundo cão",
                "1234567890",
                "147258369",
                StatusTransacao.AUTORIZADO);
        FormaPagamento forma = new FormaPagamento(TipoFormaPagamento.AVISTA, 1);
        return new Pagamento("4444********1234", "100023568900001", descricao, forma);
    }
}
