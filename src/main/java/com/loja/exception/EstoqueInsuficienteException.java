package com.loja.exception;

public class EstoqueInsuficienteException extends LojaException {
    public EstoqueInsuficienteException(String nomeProduto, int solicitado, int disponivel) {
        super("Estoque insuficiente para \"" + nomeProduto + "\": solicitado " + solicitado
                + ", disponível " + disponivel + ".");
    }
}
