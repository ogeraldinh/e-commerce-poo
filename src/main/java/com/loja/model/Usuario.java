package com.loja.model;

import com.loja.exception.DadosInvalidosException;

public final class Usuario {
    private final String login;
    private final String nome;
    private final Perfil perfil;
    private final String salt;
    private final String hashSenha;
    private final boolean ativo;

    public Usuario(String login, String nome, Perfil perfil, String salt, String hashSenha)
            throws DadosInvalidosException {
        this(login, nome, perfil, salt, hashSenha, true);
    }

    public Usuario(String login, String nome, Perfil perfil, String salt, String hashSenha, boolean ativo)
            throws DadosInvalidosException {
        if (login == null || !login.matches("[a-z0-9_.]{3,20}")) {
            throw new DadosInvalidosException(
                    "O login deve ter de 3 a 20 caracteres (letras minúsculas, números, '.' ou '_').");
        }
        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidosException("O nome é obrigatório.");
        }
        if (perfil == null || salt == null || salt.isBlank() || hashSenha == null || hashSenha.isBlank()) {
            throw new DadosInvalidosException("Dados do usuário incompletos.");
        }
        this.login = login;
        this.nome = nome.trim();
        this.perfil = perfil;
        this.salt = salt;
        this.hashSenha = hashSenha;
        this.ativo = ativo;
    }

    public String getLogin() { return login; }
    public String getNome() { return nome; }
    public Perfil getPerfil() { return perfil; }
    public String getSalt() { return salt; }
    public String getHashSenha() { return hashSenha; }
    public boolean isAtivo() { return ativo; }
}
