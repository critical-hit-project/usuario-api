package com.critical_hit.usuario.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

// Mesmo formato que a loja envia em POST /usuarios/{id}/compras/efetivar
public record EfetivarCompraRequest(

    @NotEmpty(message = "A lista de jogos não pode estar vazia")
    List<Long> jogosIds,

    @NotNull(message = "O valor total é obrigatório")
    @Positive(message = "O valor total deve ser positivo")
    BigDecimal valorTotal

) {}
