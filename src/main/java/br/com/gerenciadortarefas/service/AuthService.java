package br.com.gerenciadortarefas.service;

import br.com.gerenciadortarefas.domain.Perfil;
import br.com.gerenciadortarefas.domain.Usuario;
import br.com.gerenciadortarefas.dto.LoginRequest;
import br.com.gerenciadortarefas.dto.RegistroRequest;
import br.com.gerenciadortarefas.dto.TokenResponse;
import br.com.gerenciadortarefas.dto.UsuarioResponse;
import br.com.gerenciadortarefas.exception.ConflitoException;
import br.com.gerenciadortarefas.repository.UsuarioRepository;
import br.com.gerenciadortarefas.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /** Todo cadastro público recebe o perfil USER. ADMIN só via variável de ambiente. */
    @Transactional
    public UsuarioResponse registrar(RegistroRequest dados) {
        String email = dados.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflitoException("Já existe um usuário cadastrado com este e-mail.");
        }
        Usuario usuario = new Usuario(dados.nome().trim(), email,
                passwordEncoder.encode(dados.senha()), Perfil.USER);
        return UsuarioResponse.de(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest dados) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(dados.email().trim())
                .filter(u -> passwordEncoder.matches(dados.senha(), u.getPassword()))
                // Mesma mensagem para e-mail inexistente e senha errada (não revela quais e-mails existem)
                .orElseThrow(() -> new BadCredentialsException("E-mail ou senha inválidos."));

        return new TokenResponse(jwtService.gerarToken(usuario), "Bearer",
                jwtService.getValidadeEmSegundos(), UsuarioResponse.de(usuario));
    }
}
