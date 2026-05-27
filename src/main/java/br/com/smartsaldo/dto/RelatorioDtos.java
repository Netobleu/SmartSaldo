package br.com.smartsaldo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class RelatorioDtos {
    private RelatorioDtos() {
    }

    public record TotalPorNomeResponse(String nome, BigDecimal total) {
    }

    public record TotalPorDiaResponse(LocalDate data, BigDecimal total) {
    }

    public record TotalPorSemanaResponse(Integer semana, BigDecimal total) {
    }
}
