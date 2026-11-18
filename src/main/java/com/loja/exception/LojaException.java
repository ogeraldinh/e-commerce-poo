package com.loja.exception;

public class LojaException extends Exception {
    public LojaException(String mensagem) {
        super(mensagem);
    }

    public LojaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    public boolean permiteNovaTentativa() {
        return false;
    }
}
