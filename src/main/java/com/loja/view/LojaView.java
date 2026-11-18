package com.loja.view;

import com.loja.model.Carrinho;
import com.loja.model.Compra;
import com.loja.model.Item;
import com.loja.model.Produto;
import com.loja.model.Usuario;
import com.loja.util.Formatador;

import java.util.List;

public class LojaView {
    private final Console console;

    public LojaView(Console console) {
        this.console = console;
    }

    public void produtos(List<Produto> produtos) {
        if (produtos.isEmpty()) {
            console.aviso("Nenhum produto disponível.");
            return;
        }
        console.println(String.format("%-6s %-32s %14s %8s", "ID", "PRODUTO", "PREÇO", "ESTOQUE"));
        console.println("-".repeat(64));
        for (Produto p : produtos) {
            String nome = p.getNome().length() > 32 ? p.getNome().substring(0, 29) + "..." : p.getNome();
            console.println(String.format("%-6d %-32s %14s %8d", p.getId(), nome,
                    Formatador.moeda(p.getPreco()), p.getQuantidade()));
        }
    }

    public void produto(Produto p) {
        console.println("ID........: " + p.getId());
        console.println("Nome......: " + p.getNome());
        console.println("Preço.....: " + Formatador.moeda(p.getPreco()));
        console.println("Estoque...: " + p.getQuantidade());
    }

    public void carrinho(Carrinho carrinho) {
        if (carrinho.estaVazio()) {
            console.aviso("O carrinho está vazio.");
            return;
        }
        console.println(String.format("%-6s %-26s %5s %14s %14s", "ID", "PRODUTO", "QTD", "PREÇO UNIT.", "TOTAL"));
        console.println("-".repeat(70));
        for (Item i : carrinho.getItens()) {
            String nome = i.getNome().length() > 26 ? i.getNome().substring(0, 23) + "..." : i.getNome();
            console.println(String.format("%-6d %-26s %5d %14s %14s", i.getProdutoId(), nome, i.getQuantidade(),
                    Formatador.moeda(i.getPrecoUnitario()), Formatador.moeda(i.getSubtotal())));
        }
        console.println("-".repeat(70));
        console.println(String.format("%-53s %16s", "SUBTOTAL:", Formatador.moeda(carrinho.getSubtotal())));
    }

    public void resumo(Compra compra) {
        console.println();
        console.println(Formatador.resumo(compra));
    }

    public void historico(List<Compra> compras, long totalGasto) {
        if (compras.isEmpty()) {
            console.aviso("Nenhuma compra realizada ainda.");
        } else {
            console.println(String.format("%-8s %-20s %-20s %16s", "COMPRA", "DATA/HORA", "PAGAMENTO", "VALOR FINAL"));
            console.println("-".repeat(68));
            for (Compra c : compras) {
                console.println(String.format("%-8s %-20s %-20s %16s", Formatador.idCompra(c.getId()),
                        c.getDataHora(), c.getFormaPagamento(), Formatador.moeda(c.getValorFinal())));
            }
            console.println("-".repeat(68));
        }
        console.println("TOTAL GASTO EM TODAS AS COMPRAS: " + Formatador.moeda(totalGasto));
    }

    public void vendas(List<Compra> compras, long totalVendido) {
        if (compras.isEmpty()) {
            console.aviso("Nenhuma venda realizada ainda.");
        } else {
            console.println(String.format("%-8s %-20s %-16s %-18s %14s", "COMPRA", "DATA/HORA", "COMPRADOR",
                    "PAGAMENTO", "VALOR FINAL"));
            console.println("-".repeat(80));
            for (Compra c : compras) {
                String comprador = c.getComprador().length() > 16
                        ? c.getComprador().substring(0, 13) + "..." : c.getComprador();
                console.println(String.format("%-8s %-20s %-16s %-18s %14s", Formatador.idCompra(c.getId()),
                        c.getDataHora(), comprador, c.getFormaPagamento(), Formatador.moeda(c.getValorFinal())));
            }
            console.println("-".repeat(80));
        }
        console.println("TOTAL VENDIDO: " + Formatador.moeda(totalVendido));
    }

    public void usuarios(List<Usuario> usuarios) {
        console.println(String.format("%-20s %-30s %-15s %-8s", "LOGIN", "NOME", "PERFIL", "ESTADO"));
        console.println("-".repeat(76));
        for (Usuario u : usuarios) {
            console.println(String.format("%-20s %-30s %-15s %-8s", u.getLogin(), u.getNome(), u.getPerfil(),
                    u.isAtivo() ? "Ativo" : "Inativo"));
        }
    }
}
