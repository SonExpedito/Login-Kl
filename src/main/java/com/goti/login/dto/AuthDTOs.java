package com.goti.login.dto;

public class AuthDTOs {

    public static class RegistroDTO {
        private String nome;
        private String email;
        private String senha;

        public RegistroDTO() {}

        public String nome() { return nome; }
        public String email() { return email; }
        public String senha() { return senha; }

        public String getNome() { return nome; }
        public void setNome(String nome) { this.nome = nome; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getSenha() { return senha; }
        public void setSenha(String senha) { this.senha = senha; }
    }

    public static class LoginDTO {
        private String email;
        private String senha;

        public LoginDTO() {}

        public String email() { return email; }
        public String senha() { return senha; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getSenha() { return senha; }
        public void setSenha(String senha) { this.senha = senha; }
    }

    public static class RespostaAuthDTO {
        private String token;
        private String usuarioId;
        private String nome;
        private String email;

        public RespostaAuthDTO() {}

        public RespostaAuthDTO(String token, String usuarioId, String nome, String email) {
            this.token = token;
            this.usuarioId = usuarioId;
            this.nome = nome;
            this.email = email;
        }

        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
        public String getUsuarioId() { return usuarioId; }
        public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }
        public String getNome() { return nome; }
        public void setNome(String nome) { this.nome = nome; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }
}
