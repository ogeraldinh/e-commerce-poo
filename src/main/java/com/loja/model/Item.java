package com.loja.model;

public final class Item {
    private final int produtoId;
    private final String nome;
    private final int quantidade;
    private final long precoUnitario;

    public Item(int produtoId, String nome, int quantidade, long precoUnitario) {
        this.produtoId = produtoId;
        this.nome = nome;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
    }

    public int getProdutoId() { return produtoId; }
    public String getNome() { return nome; }
    public int getQuantidade() { return quantidade; }
    public long getPrecoUnitario() { return precoUnitario; }
    public long getSubtotal() { return precoUnitario * quantidade; }
}
