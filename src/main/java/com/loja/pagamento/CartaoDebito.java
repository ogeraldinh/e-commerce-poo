package com.loja.pagamento;

public class CartaoDebito extends Cartao {
    public CartaoDebito(String numero, String titular, String validade, String cvv) {
        super(numero, titular, validade, cvv);
    }

    @Override
    public String getNome() {
        return "Cartão de débito";
    }

    @Override
    public long calcularDesconto(long subtotal) {
        return percentualDe(subtotal, 10);
    }
}
