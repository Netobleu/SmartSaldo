package br.com.smartsaldo.service;

import br.com.smartsaldo.domain.Usuario;
import br.com.smartsaldo.dto.UsuarioDtos.AlterarSenhaRequest;
import br.com.smartsaldo.dto.UsuarioDtos.UsuarioUpdateRequest;
import br.com.smartsaldo.dto.UsuarioResponse;
import br.com.smartsaldo.exception.ApiException;
import br.com.smartsaldo.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final CurrentUserService currentUserService;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, CurrentUserService currentUserService, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.currentUserService = currentUserService;
        this.passwordEncoder = passwordEncoder;
    }

    public UsuarioResponse me() {
        return UsuarioResponse.from(currentUserService.get());
    }

    @Transactional
    public UsuarioResponse update(UsuarioUpdateRequest request) {
        Usuario usuario = currentUserService.get();
        String novoEmail = request.email().toLowerCase();
        usuarioRepository.findByEmail(novoEmail)
                .filter(encontrado -> !encontrado.getId().equals(usuario.getId()))
                .ifPresent(encontrado -> {
                    throw new ApiException(HttpStatus.CONFLICT, "E-mail ja cadastrado");
                });
        usuario.setNome(request.nome());
        usuario.setEmail(novoEmail);
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    @Transactional
    public void alterarSenha(AlterarSenhaRequest request) {
        Usuario usuario = currentUserService.get();
        if (!passwordEncoder.matches(request.senhaAtual(), usuario.getSenha())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Senha atual invalida");
        }
        usuario.setSenha(passwordEncoder.encode(request.novaSenha()));
        usuarioRepository.save(usuario);
    }
}
