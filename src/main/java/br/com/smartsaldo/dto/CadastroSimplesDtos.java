package br.com.smartsaldo.dto;

import br.com.smartsaldo.domain.Categoria;
import br.com.smartsaldo.domain.FormaPagamento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class CadastroSimplesDtos {
    private CadastroSimplesDtos() {
    }

    public record CadastroSimplesRequest(
            @NotBlank @Size(max = 100) String nome
    ) {
    }

    public record CadastroSimplesResponse(
            Long id,
            String nome,
            Boolean ativo,
            Boolean padrao
    ) {
        public static CadastroSimplesResponse from(Categoria categoria) {
            return new CadastroSimplesResponse(categoria.getId(), categoria.getNome(), categoria.getAtivo(), categoria.getPadrao());
        }

        public static CadastroSimplesResponse from(FormaPagamento formaPagamento) {
            return new CadastroSimplesResponse(formaPagamento.getId(), formaPagamento.getNome(), formaPagamento.getAtivo(), formaPagamento.getPadrao());
        }
    }
}
