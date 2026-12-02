package com.goti.login.controller;

import com.goti.login.dto.AuthDTOs.*;
import com.goti.login.model.Usuario;
import com.goti.login.repository.UsuarioRepository;
import com.goti.login.security.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Locale;
import java.util.Map;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final UsuarioRepository usuarios;
    private final JwtUtil jwt;
    private final boolean secure;
    private final BCryptPasswordEncoder senhas = new BCryptPasswordEncoder();
    public AuthController(UsuarioRepository usuarios, JwtUtil jwt, @Value("${app.cookie.secure:false}") boolean secure) {
        this.usuarios = usuarios; this.jwt = jwt; this.secure = secure;
    }
    private boolean senhaValida(String senha) { return senha != null && senha.length() >= 6 && senha.getBytes(StandardCharsets.UTF_8).length <= 72; }
    private String email(String email) { return email == null ? "" : email.trim().toLowerCase(Locale.ROOT); }
    private Map<String,String> dados(Usuario u) { return Map.of("usuarioId", u.getId(), "nome", u.getNome(), "email", u.getEmail()); }
    private ResponseCookie cookie(String token, long segundos) {
        return ResponseCookie.from("jwt_token", token).httpOnly(true).secure(secure).sameSite("Lax").path("/").maxAge(segundos).build();
    }
    private ResponseEntity<?> sessao(Usuario u, HttpStatus status) {
        String token = jwt.gerarToken(u.getId(), u.getEmail(), u.getNome());
        return ResponseEntity.status(status).header(HttpHeaders.SET_COOKIE, cookie(token, 86400).toString())
            .cacheControl(CacheControl.noStore()).body(dados(u));
    }
    @PostMapping("/registro")
    public ResponseEntity<?> registrar(@RequestBody RegistroDTO dto) {
        String email = email(dto.email());
        if (dto.nome() == null || dto.nome().isBlank() || dto.nome().length() > 120 || email.length() > 254 || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+") || !senhaValida(dto.senha()))
            return ResponseEntity.badRequest().body(Map.of("erro", "Informe nome, e-mail válido e senha de 6 a 72 bytes."));
        if (usuarios.existsByEmail(email)) return ResponseEntity.status(409).body(Map.of("erro", "E-mail já cadastrado."));
        try {
            Usuario salvo = usuarios.saveAndFlush(new Usuario(email, senhas.encode(dto.senha()), dto.nome().trim()));
            return sessao(salvo, HttpStatus.CREATED);
        } catch (DataIntegrityViolationException e) { return ResponseEntity.status(409).body(Map.of("erro", "E-mail já cadastrado.")); }
    }
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO dto) {
        if (senhaValida(dto.senha())) {
            var usuario = usuarios.findByEmail(email(dto.email()));
            if (usuario.isPresent() && senhas.matches(dto.senha(), usuario.get().getSenha())) return sessao(usuario.get(), HttpStatus.OK);
        }
        return ResponseEntity.status(401).body(Map.of("erro", "E-mail ou senha inválidos."));
    }
    @GetMapping("/me")
    public ResponseEntity<?> me(@CookieValue(name="jwt_token",required=false) String token,
                                @RequestHeader(name="Authorization",required=false) String header) {
        if (token == null && header != null && header.startsWith("Bearer ")) token = header.substring(7);
        var claims = jwt.validar(token);
        return usuarios.findById(claims.getSubject()).<ResponseEntity<?>>map(u -> ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(dados(u)))
            .orElseGet(() -> ResponseEntity.status(401).body(Map.of("erro", "Usuário não encontrado.")));
    }
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() { return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie("",0).toString()).build(); }
}
