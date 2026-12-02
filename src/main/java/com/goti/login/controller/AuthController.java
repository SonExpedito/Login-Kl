package com.goti.login.controller;

import com.goti.login.dto.AuthDTOs.*;
import com.goti.login.model.Usuario;
import com.goti.login.repository.UsuarioRepository;
import com.goti.login.security.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final JwtUtil jwtUtil;

    public AuthController(UsuarioRepository usuarioRepository, JwtUtil jwtUtil) {
        this.usuarioRepository = usuarioRepository;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/registro")
    public ResponseEntity<?> registrar(@RequestBody RegistroDTO dto, HttpServletResponse response) {
        if (usuarioRepository.existsByEmail(dto.email())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("erro", "Email já cadastrado!"));
        }

        Usuario usuario = new Usuario(dto.email(), dto.senha(), dto.nome());
        Usuario salvo = usuarioRepository.save(usuario);

        String token = jwtUtil.gerarToken(salvo.getId(), salvo.getEmail(), salvo.getNome());
        adicionarCookieJwt(response, token);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new RespostaAuthDTO(token, salvo.getId(), salvo.getNome(), salvo.getEmail()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO dto, HttpServletResponse response) {
        return usuarioRepository.findByEmail(dto.email())
                .filter(u -> u.getSenha().equals(dto.senha()))
                .map(u -> {
                    String token = jwtUtil.gerarToken(u.getId(), u.getEmail(), u.getNome());
                    adicionarCookieJwt(response, token);
                    return ResponseEntity.ok(new RespostaAuthDTO(token, u.getId(), u.getNome(), u.getEmail()));
                })
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new RespostaAuthDTO(null, null, null, "Credenciais inválidas")));
    }

    // Endpoint para ler os dados do usuário atual a partir do cookie ou header
    @GetMapping("/me")
    public ResponseEntity<?> obterUsuarioAutenticado(
            @CookieValue(name = "jwt_token", required = false) String cookieToken,
            @RequestHeader(name = "Authorization", required = false) String authHeader) {

        String token = null;
        if (cookieToken != null && !cookieToken.isBlank()) {
            token = cookieToken;
        } else if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
        }

        if (token == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("erro", "Não autenticado"));
        }

        try {
            Claims claims = jwtUtil.extrairClaims(token);
            return ResponseEntity.ok(Map.of(
                    "usuarioId", claims.getSubject(),
                    "email", claims.get("email"),
                    "nome", claims.get("nome")
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("erro", "Token inválido ou expirado"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("jwt_token", "");
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        return ResponseEntity.ok(Map.of("mensagem", "Logout realizado com sucesso"));
    }

    private void adicionarCookieJwt(HttpServletResponse response, String token) {
        Cookie cookie = new Cookie("jwt_token", token);
        cookie.setHttpOnly(true);       // Protege contra ataques XSS
        cookie.setSecure(false);         // Deixe true em produção HTTPS, false para testes locais HTTP
        cookie.setPath("/");
        cookie.setMaxAge(24 * 60 * 60);  // 1 dia de duração
        response.addCookie(cookie);
    }
}
