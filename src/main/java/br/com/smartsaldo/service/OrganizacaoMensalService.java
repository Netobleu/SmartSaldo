package br.com.smartsaldo.service;

import br.com.smartsaldo.domain.OrganizacaoMensal;
import br.com.smartsaldo.domain.Usuario;
import br.com.smartsaldo.dto.OrganizacaoMensalDtos.OrganizacaoMensalRequest;
import br.com.smartsaldo.dto.OrganizacaoMensalDtos.OrganizacaoMensalResponse;
import br.com.smartsaldo.exception.ApiException;
import br.com.smartsaldo.repository.ContaFixaRepository;
import br.com.smartsaldo.repository.GastoRepository;
import br.com.smartsaldo.repository.OrganizacaoMensalRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrganizacaoMensalService {

    private final OrganizacaoMensalRepository organizacaoRepository;
    private final ContaFixaRepository contaFixaRepository;
    private final GastoRepository gastoRepository;
    private final CurrentUserService currentUserService;

    public OrganizacaoMensalService(
            OrganizacaoMensalRepository organizacaoRepository,
            ContaFixaRepository contaFixaRepository,
            GastoRepository gastoRepository,
            CurrentUserService currentUserService
    ) {
        this.organizacaoRepository = organizacaoRepository;
        this.contaFixaRepository = contaFixaRepository;
        this.gastoRepository = gastoRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public OrganizacaoMensalResponse create(OrganizacaoMensalRequest request) {
        Long usuarioId = currentUserService.id();
        if (organizacaoRepository.existsByUsuarioIdAndMesAndAno(usuarioId, request.mes(), request.ano())) {
            throw new ApiException(HttpStatus.CONFLICT, "Organizacao mensal ja cadastrada para este mes e ano");
        }
        Usuario usuario = currentUserService.get();
        OrganizacaoMensal organizacao = new OrganizacaoMensal();
        preencher(organizacao, request);
        organizacao.setUsuario(usuario);
        return toResponse(organizacaoRepository.save(organizacao));
    }

    public List<OrganizacaoMensalResponse> list(Integer mes, Integer ano) {
        Long usuarioId = currentUserService.id();
        if (mes != null && ano != null) {
            return organizacaoRepository.findByUsuarioIdAndMesAndAno(usuarioId, mes, ano).stream()
                    .map(this::toResponse)
                    .toList();
        }
        return organizacaoRepository.findByUsuarioIdOrderByAnoDescMesDesc(usuarioId).stream()
                .map(this::toResponse)
                .toList();
    }

    public OrganizacaoMensalResponse get(Long id) {
        return toResponse(findOwned(id));
    }

    public OrganizacaoMensalResponse mesAtual() {
        YearMonth atual = YearMonth.now();
        return organizacaoRepository.findByUsuarioIdAndMesAndAno(currentUserService.id(), atual.getMonthValue(), atual.getYear())
                .map(this::toResponse)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Organizacao do mes atual nao encontrada"));
    }

    @Transactional
    public OrganizacaoMensalResponse update(Long id, OrganizacaoMensalRequest request) {
        OrganizacaoMensal organizacao = findOwned(id);
        organizacaoRepository.findByUsuarioIdAndMesAndAno(currentUserService.id(), request.mes(), request.ano())
                .filter(encontrada -> !encontrada.getId().equals(id))
                .ifPresent(encontrada -> {
                    throw new ApiException(HttpStatus.CONFLICT, "Organizacao mensal ja cadastrada para este mes e ano");
                });
        preencher(organizacao, request);
        return toResponse(organizacaoRepository.save(organizacao));
    }

    @Transactional
    public void delete(Long id) {
        organizacaoRepository.delete(findOwned(id));
    }

    public OrganizacaoMensal findOwned(Long id) {
        return organizacaoRepository.findByIdAndUsuarioId(id, currentUserService.id())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Organizacao mensal nao encontrada"));
    }

    public OrganizacaoMensalResponse toResponse(OrganizacaoMensal organizacao) {
        BigDecimal contas = contaFixaRepository.sumByOrganizacao(currentUserService.id(), organizacao.getId());
        BigDecimal gastos = gastoRepository.sumByOrganizacao(currentUserService.id(), organizacao.getId());
        BigDecimal saldoDisponivel = organizacao.getSalarioMensal().subtract(contas);
        BigDecimal saldoRestante = saldoDisponivel.subtract(gastos);
        int diasMes = YearMonth.of(organizacao.getAno(), organizacao.getMes()).lengthOfMonth();
        BigDecimal limiteDiario = saldoDisponivel.divide(BigDecimal.valueOf(diasMes), 2, RoundingMode.HALF_UP);
        BigDecimal limiteSemanal = saldoDisponivel.divide(BigDecimal.valueOf(4), 2, RoundingMode.HALF_UP);
        return OrganizacaoMensalResponse.from(organizacao, contas, gastos, saldoDisponivel, saldoRestante, limiteDiario, limiteSemanal);
    }

    private void preencher(OrganizacaoMensal organizacao, OrganizacaoMensalRequest request) {
        organizacao.setMes(request.mes());
        organizacao.setAno(request.ano());
        organizacao.setSalarioMensal(request.salarioMensal());
        organizacao.setObservacao(request.observacao());
    }
}
