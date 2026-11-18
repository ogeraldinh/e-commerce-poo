package com.loja.exception;

public class ProdutoNaoEncontradoException extends LojaException {
    public ProdutoNaoEncontradoException(int id) {
        super("Produto com identificador " + id + " não encontrado.");
    }
}
