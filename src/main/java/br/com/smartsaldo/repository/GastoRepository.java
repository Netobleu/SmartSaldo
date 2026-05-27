package br.com.smartsaldo.repository;

import br.com.smartsaldo.domain.Gasto;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GastoRepository extends JpaRepository<Gasto, Long> {
    Optional<Gasto> findByIdAndUsuarioId(Long id, Long usuarioId);

    @Query("""
            select g from Gasto g
            where g.usuario.id = :usuarioId
              and (:organizacaoMensalId is null or g.organizacaoMensal.id = :organizacaoMensalId)
              and (:categoriaId is null or g.categoria.id = :categoriaId)
              and (:formaPagamentoId is null or g.formaPagamento.id = :formaPagamentoId)
              and (:dataInicio is null or g.dataGasto >= :dataInicio)
              and (:dataFim is null or g.dataGasto <= :dataFim)
            order by g.dataGasto desc, g.id desc
            """)
    List<Gasto> filtrar(
            @Param("usuarioId") Long usuarioId,
            @Param("organizacaoMensalId") Long organizacaoMensalId,
            @Param("categoriaId") Long categoriaId,
            @Param("formaPagamentoId") Long formaPagamentoId,
            @Param("dataInicio") LocalDate dataInicio,
            @Param("dataFim") LocalDate dataFim
    );

    @Query("select coalesce(sum(g.valor), 0) from Gasto g where g.usuario.id = :usuarioId and g.organizacaoMensal.id = :organizacaoMensalId")
    BigDecimal sumByOrganizacao(@Param("usuarioId") Long usuarioId, @Param("organizacaoMensalId") Long organizacaoMensalId);

    @Query("""
            select g.categoria.nome, coalesce(sum(g.valor), 0)
            from Gasto g
            where g.usuario.id = :usuarioId and g.dataGasto between :inicio and :fim
            group by g.categoria.nome
            order by sum(g.valor) desc
            """)
    List<Object[]> sumPorCategoria(@Param("usuarioId") Long usuarioId, @Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    @Query("""
            select g.formaPagamento.nome, coalesce(sum(g.valor), 0)
            from Gasto g
            where g.usuario.id = :usuarioId and g.dataGasto between :inicio and :fim
            group by g.formaPagamento.nome
            order by sum(g.valor) desc
            """)
    List<Object[]> sumPorFormaPagamento(@Param("usuarioId") Long usuarioId, @Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    @Query("""
            select g.dataGasto, coalesce(sum(g.valor), 0)
            from Gasto g
            where g.usuario.id = :usuarioId and g.dataGasto between :inicio and :fim
            group by g.dataGasto
            order by g.dataGasto asc
            """)
    List<Object[]> sumPorDia(@Param("usuarioId") Long usuarioId, @Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);
}
