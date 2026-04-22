package com.toolsjava.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.toolsjava.dto.PagamentoRequest;
import com.toolsjava.dto.PagamentoResponse;
import com.toolsjava.model.Pagamento;
import com.toolsjava.service.PagamentoService;

@RestController
@RequestMapping("/pagamentos")
public class PagamentoController {

    private final PagamentoService pagamentoService;

    public PagamentoController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    @PostMapping
    public ResponseEntity<PagamentoResponse> receber(@RequestBody PagamentoRequest request) {
        Pagamento salvo = pagamentoService.processar(request.toPagamento());
        return ResponseEntity.status(HttpStatus.CREATED).body(PagamentoResponse.from(salvo));
    }

    @GetMapping
    public ResponseEntity<List<PagamentoResponse>> listarTodos() {
        List<PagamentoResponse> pagamentos = pagamentoService.listarTodos().stream()
                .map(PagamentoResponse::from)
                .toList();
        if (pagamentos.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(pagamentos);
    }

    @GetMapping("/{id}")
    public PagamentoResponse buscarPorId(@PathVariable String id) {
        return PagamentoResponse.from(pagamentoService.buscarPorId(id));
    }

    @PostMapping("/{id}/estorno")
    public PagamentoResponse estornar(@PathVariable String id) {
        return PagamentoResponse.from(pagamentoService.estornar(id));
    }
}
