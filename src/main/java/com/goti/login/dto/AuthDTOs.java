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

}
