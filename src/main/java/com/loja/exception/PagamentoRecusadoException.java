package com.loja.exception;

public class PagamentoRecusadoException extends LojaException {
    public PagamentoRecusadoException(String mensagem) {
        super("Pagamento recusado: " + mensagem);
    }

    @Override
    public boolean permiteNovaTentativa() {
        return true;
    }
}
