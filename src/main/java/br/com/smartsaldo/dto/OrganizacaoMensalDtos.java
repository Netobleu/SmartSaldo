package br.com.smartsaldo.dto;

import br.com.smartsaldo.domain.OrganizacaoMensal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public final class OrganizacaoMensalDtos {
    private OrganizacaoMensalDtos() {
    }

    public record OrganizacaoMensalRequest(
            @NotNull @Min(1) @Max(12) Integer mes,
            @NotNull @Min(2000) Integer ano,
            @NotNull @DecimalMin("0.00") BigDecimal salarioMensal,
            @Size(max = 500) String observacao
    ) {
    }

    public record OrganizacaoMensalResponse(
            Long id,
            Integer mes,
            Integer ano,
            BigDecimal salarioMensal,
            BigDecimal totalContasFixas,
            BigDecimal totalGastos,
            BigDecimal saldoDisponivel,
            BigDecimal saldoRestante,
            BigDecimal limiteDiario,
            BigDecimal limiteSemanal,
            String observacao
    ) {
        public static OrganizacaoMensalResponse from(
                OrganizacaoMensal organizacao,
                BigDecimal totalContasFixas,
                BigDecimal totalGastos,
                BigDecimal saldoDisponivel,
                BigDecimal saldoRestante,
                BigDecimal limiteDiario,
                BigDecimal limiteSemanal
        ) {
            return new OrganizacaoMensalResponse(
                    organizacao.getId(),
                    organizacao.getMes(),
                    organizacao.getAno(),
                    organizacao.getSalarioMensal(),
                    totalContasFixas,
                    totalGastos,
                    saldoDisponivel,
                    saldoRestante,
                    limiteDiario,
                    limiteSemanal,
                    organizacao.getObservacao()
            );
        }
    }
}
