package br.com.smartsaldo.dto;

import br.com.smartsaldo.domain.ContaFixa;
import br.com.smartsaldo.domain.StatusContaFixa;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class ContaFixaDtos {
    private ContaFixaDtos() {
    }

    public record ContaFixaRequest(
            @NotNull Long organizacaoMensalId,
            @NotBlank @Size(max = 150) String nome,
            @NotNull @DecimalMin("0.01") BigDecimal valor,
            LocalDate dataVencimento,
            @Size(max = 500) String observacao,
            StatusContaFixa status
    ) {
    }

    public record ContaFixaResponse(
            Long id,
            Long organizacaoMensalId,
            String nome,
            BigDecimal valor,
            LocalDate dataVencimento,
            String observacao,
            StatusContaFixa status
    ) {
        public static ContaFixaResponse from(ContaFixa conta) {
            return new ContaFixaResponse(
                    conta.getId(),
                    conta.getOrganizacaoMensal().getId(),
                    conta.getNome(),
                    conta.getValor(),
                    conta.getDataVencimento(),
                    conta.getObservacao(),
                    conta.getStatus()
            );
        }
    }
}
