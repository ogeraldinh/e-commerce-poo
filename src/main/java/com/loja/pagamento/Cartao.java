package com.loja.pagamento;

import com.loja.exception.PagamentoRecusadoException;

import java.time.LocalDateTime;

public abstract class Cartao extends FormaPagamento {
    private final String numero;
    private final String titular;
    private final String validade;
    private final String cvv;

    protected Cartao(String numero, String titular, String validade, String cvv) {
        this.numero = numero;
        this.titular = titular;
        this.validade = validade;
        this.cvv = cvv;
    }

    @Override
    protected void validarDados() throws PagamentoRecusadoException {
        String digitos = numero == null ? "" : numero.replaceAll("\\s", "");
        if (!digitos.matches("\\d{16}")) {
            throw new PagamentoRecusadoException("o número do cartão deve ter 16 dígitos.");
        }
        if (titular == null || titular.isBlank()) {
            throw new PagamentoRecusadoException("informe o nome do titular.");
        }
        if (validade == null || !validade.trim().matches("(0[1-9]|1[0-2])/\\d{2}")) {
            throw new PagamentoRecusadoException("validade inválida (use o formato MM/AA).");
        }
        String[] partes = validade.trim().split("/");
        int vencimento = (2000 + Integer.parseInt(partes[1])) * 12 + Integer.parseInt(partes[0]);
        LocalDateTime agora = LocalDateTime.now();
        if (vencimento < agora.getYear() * 12 + agora.getMonthValue()) {
            throw new PagamentoRecusadoException("cartão vencido.");
        }
        if (cvv == null || !cvv.trim().matches("\\d{3}")) {
            throw new PagamentoRecusadoException("o CVV deve ter 3 dígitos.");
        }
    }
}
