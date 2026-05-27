package br.com.smartsaldo.service;

import br.com.smartsaldo.domain.Gasto;
import br.com.smartsaldo.dto.GastoDtos.GastoRequest;
import br.com.smartsaldo.dto.GastoDtos.GastoResponse;
import br.com.smartsaldo.exception.ApiException;
import br.com.smartsaldo.repository.GastoRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GastoService {

    private final GastoRepository gastoRepository;
    private final OrganizacaoMensalService organizacaoMensalService;
    private final CategoriaService categoriaService;
    private final FormaPagamentoService formaPagamentoService;
    private final CurrentUserService currentUserService;

    public GastoService(
            GastoRepository gastoRepository,
            OrganizacaoMensalService organizacaoMensalService,
            CategoriaService categoriaService,
            FormaPagamentoService formaPagamentoService,
            CurrentUserService currentUserService
    ) {
        this.gastoRepository = gastoRepository;
        this.organizacaoMensalService = organizacaoMensalService;
        this.categoriaService = categoriaService;
        this.formaPagamentoService = formaPagamentoService;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public GastoResponse create(GastoRequest request) {
        Gasto gasto = new Gasto();
        gasto.setUsuario(currentUserService.get());
        preencher(gasto, request);
        return GastoResponse.from(gastoRepository.save(gasto));
    }

    public List<GastoResponse> list(Long organizacaoMensalId, LocalDate dataInicio, LocalDate dataFim, Long categoriaId, Long formaPagamentoId) {
        return gastoRepository.filtrar(currentUserService.id(), organizacaoMensalId, categoriaId, formaPagamentoId, dataInicio, dataFim).stream()
                .map(GastoResponse::from)
                .toList();
    }

    public GastoResponse get(Long id) {
        return GastoResponse.from(findOwned(id));
    }

    @Transactional
    public GastoResponse update(Long id, GastoRequest request) {
        Gasto gasto = findOwned(id);
        preencher(gasto, request);
        return GastoResponse.from(gastoRepository.save(gasto));
    }

    @Transactional
    public void delete(Long id) {
        gastoRepository.delete(findOwned(id));
    }

    private Gasto findOwned(Long id) {
        return gastoRepository.findByIdAndUsuarioId(id, currentUserService.id())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Gasto nao encontrado"));
    }

    private void preencher(Gasto gasto, GastoRequest request) {
        gasto.setOrganizacaoMensal(organizacaoMensalService.findOwned(request.organizacaoMensalId()));
        gasto.setCategoria(categoriaService.findDisponivel(request.categoriaId()));
        gasto.setFormaPagamento(formaPagamentoService.findDisponivel(request.formaPagamentoId()));
        gasto.setValor(request.valor());
        gasto.setDataGasto(request.dataGasto());
        gasto.setDescricao(request.descricao());
        gasto.setObservacao(request.observacao());
    }
}
