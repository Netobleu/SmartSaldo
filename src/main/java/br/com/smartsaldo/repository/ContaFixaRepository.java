package br.com.smartsaldo.repository;

import br.com.smartsaldo.domain.ContaFixa;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContaFixaRepository extends JpaRepository<ContaFixa, Long> {
    List<ContaFixa> findByUsuarioIdOrderByDataVencimentoAsc(Long usuarioId);
    List<ContaFixa> findByUsuarioIdAndOrganizacaoMensalIdOrderByDataVencimentoAsc(Long usuarioId, Long organizacaoMensalId);
    Optional<ContaFixa> findByIdAndUsuarioId(Long id, Long usuarioId);

    @Query("select coalesce(sum(c.valor), 0) from ContaFixa c where c.usuario.id = :usuarioId and c.organizacaoMensal.id = :organizacaoMensalId")
    BigDecimal sumByOrganizacao(@Param("usuarioId") Long usuarioId, @Param("organizacaoMensalId") Long organizacaoMensalId);
}
