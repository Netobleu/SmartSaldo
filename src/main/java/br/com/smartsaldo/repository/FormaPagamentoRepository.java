package br.com.smartsaldo.repository;

import br.com.smartsaldo.domain.FormaPagamento;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FormaPagamentoRepository extends JpaRepository<FormaPagamento, Long> {
    @Query("select f from FormaPagamento f where f.ativo = true and (f.padrao = true or f.usuario.id = :usuarioId) order by f.padrao desc, f.nome asc")
    List<FormaPagamento> findDisponiveis(@Param("usuarioId") Long usuarioId);

    @Query("select f from FormaPagamento f where f.id = :id and (f.padrao = true or f.usuario.id = :usuarioId)")
    Optional<FormaPagamento> findDisponivelById(@Param("id") Long id, @Param("usuarioId") Long usuarioId);

    Optional<FormaPagamento> findByIdAndUsuarioId(Long id, Long usuarioId);
}
