package br.com.smartsaldo.service;

import br.com.smartsaldo.domain.Categoria;
import br.com.smartsaldo.dto.CadastroSimplesDtos.CadastroSimplesRequest;
import br.com.smartsaldo.dto.CadastroSimplesDtos.CadastroSimplesResponse;
import br.com.smartsaldo.exception.ApiException;
import br.com.smartsaldo.repository.CategoriaRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final CurrentUserService currentUserService;

    public CategoriaService(CategoriaRepository categoriaRepository, CurrentUserService currentUserService) {
        this.categoriaRepository = categoriaRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public CadastroSimplesResponse create(CadastroSimplesRequest request) {
        Categoria categoria = new Categoria();
        categoria.setUsuario(currentUserService.get());
        categoria.setNome(request.nome());
        categoria.setAtivo(true);
        categoria.setPadrao(false);
        return CadastroSimplesResponse.from(categoriaRepository.save(categoria));
    }

    public List<CadastroSimplesResponse> list() {
        return categoriaRepository.findDisponiveis(currentUserService.id()).stream()
                .map(CadastroSimplesResponse::from)
                .toList();
    }

    public CadastroSimplesResponse get(Long id) {
        return CadastroSimplesResponse.from(findDisponivel(id));
    }

    @Transactional
    public CadastroSimplesResponse update(Long id, CadastroSimplesRequest request) {
        Categoria categoria = findCustom(id);
        categoria.setNome(request.nome());
        return CadastroSimplesResponse.from(categoriaRepository.save(categoria));
    }

    @Transactional
    public void delete(Long id) {
        Categoria categoria = findCustom(id);
        categoria.setAtivo(false);
        categoriaRepository.save(categoria);
    }

    public Categoria findDisponivel(Long id) {
        return categoriaRepository.findDisponivelById(id, currentUserService.id())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Categoria nao encontrada"));
    }

    private Categoria findCustom(Long id) {
        return categoriaRepository.findByIdAndUsuarioId(id, currentUserService.id())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Categoria personalizada nao encontrada"));
    }
}
