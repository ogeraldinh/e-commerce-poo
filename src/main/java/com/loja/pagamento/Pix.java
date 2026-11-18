package com.loja.pagamento;

import com.loja.exception.PagamentoRecusadoException;

public class Pix extends FormaPagamento {
    private final String chave;

    public Pix(String chave) {
        this.chave = chave;
    }

    @Override
    public String getNome() {
        return "Pix";
    }

    @Override
    public long calcularDesconto(long subtotal) {
        return percentualDe(subtotal, 5);
    }

    @Override
    protected void validarDados() throws PagamentoRecusadoException {
        if (chave == null || chave.trim().length() < 5) {
            throw new PagamentoRecusadoException("informe uma chave Pix válida (mínimo de 5 caracteres).");
        }
    }
}
