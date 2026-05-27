package br.com.smartsaldo.dto;

import br.com.smartsaldo.domain.Gasto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class GastoDtos {
    private GastoDtos() {
    }

    public record GastoRequest(
            @NotNull Long organizacaoMensalId,
            @NotNull Long categoriaId,
            @NotNull Long formaPagamentoId,
            @NotNull @DecimalMin("0.01") BigDecimal valor,
            @NotNull LocalDate dataGasto,
            @Size(max = 200) String descricao,
            @Size(max = 500) String observacao
    ) {
    }

    public record GastoResponse(
            Long id,
            Long organizacaoMensalId,
            Long categoriaId,
            String categoria,
            Long formaPagamentoId,
            String formaPagamento,
            BigDecimal valor,
            LocalDate dataGasto,
            String descricao,
            String observacao
    ) {
        public static GastoResponse from(Gasto gasto) {
            return new GastoResponse(
                    gasto.getId(),
                    gasto.getOrganizacaoMensal().getId(),
                    gasto.getCategoria().getId(),
                    gasto.getCategoria().getNome(),
                    gasto.getFormaPagamento().getId(),
                    gasto.getFormaPagamento().getNome(),
                    gasto.getValor(),
                    gasto.getDataGasto(),
                    gasto.getDescricao(),
                    gasto.getObservacao()
            );
        }
    }
}
