package com.loja.exception;

public class DadosInvalidosException extends LojaException {
    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }

    @Override
    public boolean permiteNovaTentativa() {
        return true;
    }
}
