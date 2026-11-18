package com.loja.exception;

public class AutenticacaoException extends LojaException {
    public AutenticacaoException(String mensagem) {
        super(mensagem);
    }

    @Override
    public boolean permiteNovaTentativa() {
        return true;
    }
}
