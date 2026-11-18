package com.loja.exception;

public class CarrinhoVazioException extends LojaException {
    public CarrinhoVazioException() {
        super("O carrinho está vazio. Adicione produtos antes de finalizar a compra.");
    }
}
