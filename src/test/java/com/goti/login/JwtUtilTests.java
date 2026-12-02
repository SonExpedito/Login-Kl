package com.goti.login;

import com.goti.login.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTests {
    @Test void tokenIdentificaUsuarioERejeitaOutraChave() {
        var jwt = new JwtUtil("chave-local-de-teste-com-mais-de-32-bytes");
        var token = jwt.gerarToken("usuario-1", "teste@example.com", "Teste");
        assertEquals("usuario-1", jwt.validar(token).getSubject());
        var outra = new JwtUtil("outra-chave-local-de-teste-com-32-bytes");
        assertThrows(ResponseStatusException.class, () -> outra.validar(token));
        assertThrows(ResponseStatusException.class, () -> jwt.validar(null));
    }
}
