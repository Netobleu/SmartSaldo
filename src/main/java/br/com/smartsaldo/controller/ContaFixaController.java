package br.com.smartsaldo.controller;

import br.com.smartsaldo.dto.ContaFixaDtos.ContaFixaRequest;
import br.com.smartsaldo.dto.ContaFixaDtos.ContaFixaResponse;
import br.com.smartsaldo.service.ContaFixaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/contas-fixas")
public class ContaFixaController {

    private final ContaFixaService service;

    public ContaFixaController(ContaFixaService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContaFixaResponse create(@Valid @RequestBody ContaFixaRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<ContaFixaResponse> list(@RequestParam(required = false) Long organizacaoMensalId) {
        return service.list(organizacaoMensalId);
    }

    @GetMapping("/{id}")
    public ContaFixaResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public ContaFixaResponse update(@PathVariable Long id, @Valid @RequestBody ContaFixaRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PatchMapping("/{id}/pagar")
    public ContaFixaResponse pagar(@PathVariable Long id) {
        return service.pagar(id);
    }

    @PatchMapping("/{id}/pendente")
    public ContaFixaResponse pendente(@PathVariable Long id) {
        return service.pendente(id);
    }
}
