package com.loja.model;

import com.loja.exception.EstoqueInsuficienteException;
import com.loja.exception.ProdutoNaoEncontradoException;
import com.loja.exception.QuantidadeInvalidaException;

import java.util.ArrayList;
import java.util.List;

public class Carrinho {
    private final List<Item> itens = new ArrayList<>();

    public void adicionar(Produto produto, int quantidade)
            throws QuantidadeInvalidaException, EstoqueInsuficienteException {
        validarQuantidade(quantidade);
        int posicao = posicaoDe(produto.getId());
        int total = quantidade + (posicao < 0 ? 0 : itens.get(posicao).getQuantidade());
        verificarEstoque(produto, total);
        Item novo = new Item(produto.getId(), produto.getNome(), total, produto.getPreco());
        if (posicao < 0) {
            itens.add(novo);
        } else {
            itens.set(posicao, novo);
        }
    }

    public void alterarQuantidade(Produto produto, int novaQuantidade)
            throws QuantidadeInvalidaException, EstoqueInsuficienteException, ProdutoNaoEncontradoException {
        int posicao = posicaoDe(produto.getId());
        if (posicao < 0) {
            throw new ProdutoNaoEncontradoException(produto.getId());
        }
        validarQuantidade(novaQuantidade);
        verificarEstoque(produto, novaQuantidade);
        itens.set(posicao, new Item(produto.getId(), produto.getNome(), novaQuantidade, produto.getPreco()));
    }

    public void remover(int produtoId) throws ProdutoNaoEncontradoException {
        int posicao = posicaoDe(produtoId);
        if (posicao < 0) {
            throw new ProdutoNaoEncontradoException(produtoId);
        }
        itens.remove(posicao);
    }

    public List<Item> getItens() {
        return new ArrayList<>(itens);
    }

    public long getSubtotal() {
        long soma = 0;
        for (Item item : itens) {
            soma += item.getSubtotal();
        }
        return soma;
    }

    public boolean estaVazio() {
        return itens.isEmpty();
    }

    public void limpar() {
        itens.clear();
    }

    private int posicaoDe(int produtoId) {
        for (int i = 0; i < itens.size(); i++) {
            if (itens.get(i).getProdutoId() == produtoId) {
                return i;
            }
        }
        return -1;
    }

    private static void validarQuantidade(int quantidade) throws QuantidadeInvalidaException {
        if (quantidade <= 0) {
            throw new QuantidadeInvalidaException("A quantidade deve ser maior que zero.");
        }
    }

    private static void verificarEstoque(Produto produto, int quantidadeTotal) throws EstoqueInsuficienteException {
        if (quantidadeTotal > produto.getQuantidade()) {
            throw new EstoqueInsuficienteException(produto.getNome(), quantidadeTotal, produto.getQuantidade());
        }
    }
}
