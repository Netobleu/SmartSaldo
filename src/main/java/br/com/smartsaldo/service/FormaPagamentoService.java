package br.com.smartsaldo.service;

import br.com.smartsaldo.domain.FormaPagamento;
import br.com.smartsaldo.dto.CadastroSimplesDtos.CadastroSimplesRequest;
import br.com.smartsaldo.dto.CadastroSimplesDtos.CadastroSimplesResponse;
import br.com.smartsaldo.exception.ApiException;
import br.com.smartsaldo.repository.FormaPagamentoRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FormaPagamentoService {

    private final FormaPagamentoRepository formaPagamentoRepository;
    private final CurrentUserService currentUserService;

    public FormaPagamentoService(FormaPagamentoRepository formaPagamentoRepository, CurrentUserService currentUserService) {
        this.formaPagamentoRepository = formaPagamentoRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public CadastroSimplesResponse create(CadastroSimplesRequest request) {
        FormaPagamento forma = new FormaPagamento();
        forma.setUsuario(currentUserService.get());
        forma.setNome(request.nome());
        forma.setAtivo(true);
        forma.setPadrao(false);
        return CadastroSimplesResponse.from(formaPagamentoRepository.save(forma));
    }

    public List<CadastroSimplesResponse> list() {
        return formaPagamentoRepository.findDisponiveis(currentUserService.id()).stream()
                .map(CadastroSimplesResponse::from)
                .toList();
    }

    public CadastroSimplesResponse get(Long id) {
        return CadastroSimplesResponse.from(findDisponivel(id));
    }

    @Transactional
    public CadastroSimplesResponse update(Long id, CadastroSimplesRequest request) {
        FormaPagamento forma = findCustom(id);
        forma.setNome(request.nome());
        return CadastroSimplesResponse.from(formaPagamentoRepository.save(forma));
    }

    @Transactional
    public void delete(Long id) {
        FormaPagamento forma = findCustom(id);
        forma.setAtivo(false);
        formaPagamentoRepository.save(forma);
    }

    public FormaPagamento findDisponivel(Long id) {
        return formaPagamentoRepository.findDisponivelById(id, currentUserService.id())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Forma de pagamento nao encontrada"));
    }

    private FormaPagamento findCustom(Long id) {
        return formaPagamentoRepository.findByIdAndUsuarioId(id, currentUserService.id())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Forma de pagamento personalizada nao encontrada"));
    }
}
