package com.loja.pagamento;

import com.loja.exception.PagamentoRecusadoException;

public abstract class FormaPagamento {
    public abstract String getNome();

    public abstract long calcularDesconto(long subtotal);

    protected abstract void validarDados() throws PagamentoRecusadoException;

    public long calcularValorFinal(long subtotal) {
        return subtotal - calcularDesconto(subtotal);
    }

    public final void processar(long valorFinal) throws PagamentoRecusadoException {
        if (valorFinal <= 0) {
            throw new PagamentoRecusadoException("o valor a pagar é inválido.");
        }
        validarDados();
    }

    protected static long percentualDe(long subtotal, int percentual) {
        return (subtotal * percentual + 50) / 100;
    }
}
