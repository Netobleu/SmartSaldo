package br.com.smartsaldo.service;

import br.com.smartsaldo.domain.ContaFixa;
import br.com.smartsaldo.domain.StatusContaFixa;
import br.com.smartsaldo.dto.ContaFixaDtos.ContaFixaRequest;
import br.com.smartsaldo.dto.ContaFixaDtos.ContaFixaResponse;
import br.com.smartsaldo.exception.ApiException;
import br.com.smartsaldo.repository.ContaFixaRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContaFixaService {

    private final ContaFixaRepository contaFixaRepository;
    private final OrganizacaoMensalService organizacaoMensalService;
    private final CurrentUserService currentUserService;

    public ContaFixaService(
            ContaFixaRepository contaFixaRepository,
            OrganizacaoMensalService organizacaoMensalService,
            CurrentUserService currentUserService
    ) {
        this.contaFixaRepository = contaFixaRepository;
        this.organizacaoMensalService = organizacaoMensalService;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public ContaFixaResponse create(ContaFixaRequest request) {
        ContaFixa conta = new ContaFixa();
        conta.setUsuario(currentUserService.get());
        preencher(conta, request);
        return ContaFixaResponse.from(contaFixaRepository.save(conta));
    }

    public List<ContaFixaResponse> list(Long organizacaoMensalId) {
        Long usuarioId = currentUserService.id();
        List<ContaFixa> contas = organizacaoMensalId == null
                ? contaFixaRepository.findByUsuarioIdOrderByDataVencimentoAsc(usuarioId)
                : contaFixaRepository.findByUsuarioIdAndOrganizacaoMensalIdOrderByDataVencimentoAsc(usuarioId, organizacaoMensalId);
        return contas.stream().map(ContaFixaResponse::from).toList();
    }

    public ContaFixaResponse get(Long id) {
        return ContaFixaResponse.from(findOwned(id));
    }

    @Transactional
    public ContaFixaResponse update(Long id, ContaFixaRequest request) {
        ContaFixa conta = findOwned(id);
        preencher(conta, request);
        return ContaFixaResponse.from(contaFixaRepository.save(conta));
    }

    @Transactional
    public void delete(Long id) {
        contaFixaRepository.delete(findOwned(id));
    }

    @Transactional
    public ContaFixaResponse pagar(Long id) {
        ContaFixa conta = findOwned(id);
        conta.setStatus(StatusContaFixa.PAGA);
        return ContaFixaResponse.from(contaFixaRepository.save(conta));
    }

    @Transactional
    public ContaFixaResponse pendente(Long id) {
        ContaFixa conta = findOwned(id);
        conta.setStatus(StatusContaFixa.PENDENTE);
        return ContaFixaResponse.from(contaFixaRepository.save(conta));
    }

    private ContaFixa findOwned(Long id) {
        return contaFixaRepository.findByIdAndUsuarioId(id, currentUserService.id())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Conta fixa nao encontrada"));
    }

    private void preencher(ContaFixa conta, ContaFixaRequest request) {
        conta.setOrganizacaoMensal(organizacaoMensalService.findOwned(request.organizacaoMensalId()));
        conta.setNome(request.nome());
        conta.setValor(request.valor());
        conta.setDataVencimento(request.dataVencimento());
        conta.setObservacao(request.observacao());
        conta.setStatus(request.status() == null ? StatusContaFixa.PENDENTE : request.status());
    }
}
