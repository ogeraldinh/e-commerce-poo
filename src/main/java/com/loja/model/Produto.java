package com.loja.model;

import com.loja.exception.DadosInvalidosException;

public final class Produto {
    private final int id;
    private final String nome;
    private final long preco;
    private final int quantidade;

    public Produto(int id, String nome, long preco, int quantidade) throws DadosInvalidosException {
        if (id <= 0) {
            throw new DadosInvalidosException("O identificador deve ser um número inteiro positivo.");
        }
        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidosException("O nome do produto é obrigatório.");
        }
        if (preco < 0) {
            throw new DadosInvalidosException("O preço não pode ser negativo.");
        }
        if (preco == 0) {
            throw new DadosInvalidosException("O preço deve ser maior que zero.");
        }
        if (quantidade < 0) {
            throw new DadosInvalidosException("A quantidade em estoque não pode ser negativa.");
        }
        this.id = id;
        this.nome = nome.trim();
        this.preco = preco;
        this.quantidade = quantidade;
    }

    private Produto(Produto base, int novaQuantidade) {
        this.id = base.id;
        this.nome = base.nome;
        this.preco = base.preco;
        this.quantidade = novaQuantidade;
    }

    public Produto comQuantidade(int novaQuantidade) {
        return new Produto(this, novaQuantidade);
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public long getPreco() { return preco; }
    public int getQuantidade() { return quantidade; }
}
