package com.loja.model;

public enum Perfil {
    ADMINISTRADOR("Administrador"),
    COMPRADOR("Comprador");

    private final String descricao;

    Perfil(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
