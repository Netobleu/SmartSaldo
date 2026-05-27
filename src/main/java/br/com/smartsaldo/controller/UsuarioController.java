package br.com.smartsaldo.controller;

import br.com.smartsaldo.dto.UsuarioDtos.AlterarSenhaRequest;
import br.com.smartsaldo.dto.UsuarioDtos.UsuarioUpdateRequest;
import br.com.smartsaldo.dto.UsuarioResponse;
import br.com.smartsaldo.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/me")
    public UsuarioResponse me() {
        return usuarioService.me();
    }

    @PutMapping("/me")
    public UsuarioResponse update(@Valid @RequestBody UsuarioUpdateRequest request) {
        return usuarioService.update(request);
    }

    @PatchMapping("/me/senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void alterarSenha(@Valid @RequestBody AlterarSenhaRequest request) {
        usuarioService.alterarSenha(request);
    }
}
