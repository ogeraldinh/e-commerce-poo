package com.loja.model;

import java.util.List;

public final class Compra {
    private final int id;
    private final String dataHora;
    private final String comprador;
    private final List<Item> itens;
    private final String formaPagamento;
    private final long subtotal;
    private final long desconto;
    private final long valorFinal;

    public Compra(int id, String dataHora, String comprador, List<Item> itens, String formaPagamento,
                  long subtotal, long desconto, long valorFinal) {
        this.id = id;
        this.dataHora = dataHora;
        this.comprador = comprador;
        this.itens = itens;
        this.formaPagamento = formaPagamento;
        this.subtotal = subtotal;
        this.desconto = desconto;
        this.valorFinal = valorFinal;
    }

    public int getId() { return id; }
    public String getDataHora() { return dataHora; }
    public String getComprador() { return comprador; }
    public List<Item> getItens() { return itens; }
    public String getFormaPagamento() { return formaPagamento; }
    public long getSubtotal() { return subtotal; }
    public long getDesconto() { return desconto; }
    public long getValorFinal() { return valorFinal; }
}
