package br.com.smartsaldo.repository;

import br.com.smartsaldo.domain.Categoria;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    @Query("select c from Categoria c where c.ativo = true and (c.padrao = true or c.usuario.id = :usuarioId) order by c.padrao desc, c.nome asc")
    List<Categoria> findDisponiveis(@Param("usuarioId") Long usuarioId);

    @Query("select c from Categoria c where c.id = :id and (c.padrao = true or c.usuario.id = :usuarioId)")
    Optional<Categoria> findDisponivelById(@Param("id") Long id, @Param("usuarioId") Long usuarioId);

    Optional<Categoria> findByIdAndUsuarioId(Long id, Long usuarioId);
}
