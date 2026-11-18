package com.loja.service;

import com.loja.exception.DadosInvalidosException;
import com.loja.exception.LojaException;
import com.loja.exception.PersistenciaException;
import com.loja.exception.ProdutoNaoEncontradoException;
import com.loja.model.Produto;
import com.loja.repository.Repositorio;

import java.util.ArrayList;
import java.util.List;

public class ProdutoService {
    private final Repositorio repositorio;
    private List<Produto> produtos = new ArrayList<>();

    public ProdutoService(Repositorio repositorio) {
        this.repositorio = repositorio;
    }

    public void carregar() throws PersistenciaException {
        this.produtos = repositorio.carregarProdutos();
    }

    public List<Produto> listar() {
        return new ArrayList<>(produtos);
    }

    public List<Produto> listarDisponiveis() {
        List<Produto> disponiveis = new ArrayList<>();
        for (Produto p : produtos) {
            if (p.getQuantidade() > 0) {
                disponiveis.add(p);
            }
        }
        return disponiveis;
    }

    public Produto buscar(int id) throws ProdutoNaoEncontradoException {
        for (Produto p : produtos) {
            if (p.getId() == id) {
                return p;
            }
        }
        throw new ProdutoNaoEncontradoException(id);
    }

    public Produto cadastrar(int id, String nome, long preco, int quantidade) throws LojaException {
        for (Produto p : produtos) {
            if (p.getId() == id) {
                throw new DadosInvalidosException("Já existe um produto com o identificador " + id + ".");
            }
        }
        Produto novo = new Produto(id, nome, preco, quantidade);
        List<Produto> copia = new ArrayList<>(produtos);
        int posicao = 0;
        while (posicao < copia.size() && copia.get(posicao).getId() < id) {
            posicao++;
        }
        copia.add(posicao, novo);
        persistir(copia);
        return novo;
    }

    public Produto editar(int id, String nome, long preco, int quantidade) throws LojaException {
        Produto atual = buscar(id);
        Produto editado = new Produto(id, nome, preco, quantidade);
        List<Produto> copia = new ArrayList<>(produtos);
        copia.set(copia.indexOf(atual), editado);
        persistir(copia);
        return editado;
    }

    public void remover(int id) throws LojaException {
        Produto atual = buscar(id);
        List<Produto> copia = new ArrayList<>(produtos);
        copia.remove(atual);
        persistir(copia);
    }

    List<Produto> copiaDoCatalogo() {
        return new ArrayList<>(produtos);
    }

    void aplicarEstoqueGravado(List<Produto> atualizados) {
        List<Produto> copia = new ArrayList<>(produtos);
        for (Produto novo : atualizados) {
            for (int i = 0; i < copia.size(); i++) {
                if (copia.get(i).getId() == novo.getId()) {
                    copia.set(i, novo);
                }
            }
        }
        this.produtos = copia;
    }

    private void persistir(List<Produto> novoEstado) throws PersistenciaException {
        repositorio.salvarProdutos(novoEstado);
        this.produtos = novoEstado;
    }
}
