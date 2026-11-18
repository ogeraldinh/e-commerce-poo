package com.loja.pagamento;

public class CartaoCredito extends Cartao {
    public CartaoCredito(String numero, String titular, String validade, String cvv) {
        super(numero, titular, validade, cvv);
    }

    @Override
    public String getNome() {
        return "Cartão de crédito";
    }

    @Override
    public long calcularDesconto(long subtotal) {
        return 0;
    }
}
