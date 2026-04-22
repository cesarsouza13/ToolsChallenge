package com.toolsjava.repository;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

import com.toolsjava.model.Pagamento;

@Repository
public class PagamentoRepository {

    private final Map<String, Pagamento> pagamentos = new ConcurrentHashMap<>();

    public Pagamento salvar(Pagamento pagamento) {
        pagamentos.put(pagamento.getId(), pagamento);
        return pagamento;
    }

    public Optional<Pagamento> buscarPorId(String id) {
        return Optional.ofNullable(pagamentos.get(id));
    }

    public Collection<Pagamento> listarTodos() {
        return pagamentos.values();
    }

    public boolean existePorId(String id) {
        return pagamentos.containsKey(id);
    }
}
