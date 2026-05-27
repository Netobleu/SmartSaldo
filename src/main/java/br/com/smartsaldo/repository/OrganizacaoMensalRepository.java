package br.com.smartsaldo.repository;

import br.com.smartsaldo.domain.OrganizacaoMensal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizacaoMensalRepository extends JpaRepository<OrganizacaoMensal, Long> {
    List<OrganizacaoMensal> findByUsuarioIdOrderByAnoDescMesDesc(Long usuarioId);
    Optional<OrganizacaoMensal> findByIdAndUsuarioId(Long id, Long usuarioId);
    Optional<OrganizacaoMensal> findByUsuarioIdAndMesAndAno(Long usuarioId, Integer mes, Integer ano);
    boolean existsByUsuarioIdAndMesAndAno(Long usuarioId, Integer mes, Integer ano);
}
