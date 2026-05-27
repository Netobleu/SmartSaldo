package br.com.smartsaldo.service;

import br.com.smartsaldo.domain.Role;
import br.com.smartsaldo.domain.Usuario;
import br.com.smartsaldo.dto.AuthDtos.AuthResponse;
import br.com.smartsaldo.dto.AuthDtos.LoginRequest;
import br.com.smartsaldo.dto.AuthDtos.RegisterRequest;
import br.com.smartsaldo.dto.UsuarioResponse;
import br.com.smartsaldo.exception.ApiException;
import br.com.smartsaldo.repository.RoleRepository;
import br.com.smartsaldo.repository.UsuarioRepository;
import br.com.smartsaldo.security.JwtService;
import br.com.smartsaldo.security.UserPrincipal;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "E-mail ja cadastrado");
        }
        Role role = roleRepository.findByNome("ROLE_USER")
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Role padrao nao encontrada"));

        Usuario usuario = new Usuario();
        usuario.setNome(request.nome());
        usuario.setEmail(request.email().toLowerCase());
        usuario.setSenha(passwordEncoder.encode(request.senha()));
        usuario.setRoles(Set.of(role));

        Usuario salvo = usuarioRepository.save(usuario);
        String token = jwtService.generateToken(new UserPrincipal(salvo));
        return new AuthResponse(token, "Bearer", UsuarioResponse.from(salvo));
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email().toLowerCase(), request.senha()));
        Usuario usuario = usuarioRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Credenciais invalidas"));
        String token = jwtService.generateToken(new UserPrincipal(usuario));
        return new AuthResponse(token, "Bearer", UsuarioResponse.from(usuario));
    }
}
