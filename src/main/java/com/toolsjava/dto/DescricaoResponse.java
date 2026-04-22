package com.toolsjava.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.toolsjava.model.Descricao;
import com.toolsjava.model.StatusTransacao;

public record DescricaoResponse(
        BigDecimal valor,
        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss") LocalDateTime dataHora,
        String estabelecimento,
        String nsu,
        String codigoAutorizacao,
        StatusTransacao status
) {

    public static DescricaoResponse from(Descricao descricao) {
        if (descricao == null) {
            return null;
        }
        return new DescricaoResponse(
                descricao.getValor(),
                descricao.getDataHora(),
                descricao.getEstabelecimento(),
                descricao.getNsu(),
                descricao.getCodigoAutorizacao(),
                descricao.getStatus()
        );
    }
}
