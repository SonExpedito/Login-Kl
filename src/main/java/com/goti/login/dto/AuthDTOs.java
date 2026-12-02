package com.goti.login.dto;

public class AuthDTOs {
    public record RegistroDTO(String nome, String email, String senha) {}
    public record LoginDTO(String email, String senha) {}
    public record RespostaAuthDTO(String token, String usuarioId, String nome, String email) {}
}
