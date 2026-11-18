package com.loja.util;

import com.loja.exception.DadosInvalidosException;
import com.loja.exception.QuantidadeInvalidaException;
import com.loja.model.Compra;
import com.loja.model.Item;

public final class Formatador {
    private Formatador() { }

    public static String moeda(long centavos) {
        String reais = String.valueOf(Math.abs(centavos) / 100);
        String milhares = "";
        for (int i = 0; i < reais.length(); i++) {
            if (i > 0 && (reais.length() - i) % 3 == 0) {
                milhares += ".";
            }
            milhares += reais.charAt(i);
        }
        return String.format("%sR$ %s,%02d", centavos < 0 ? "-" : "", milhares, Math.abs(centavos) % 100);
    }

    public static String idCompra(int id) {
        return String.format("%05d", id);
    }

    public static int parseInteiro(String texto, String campo) throws DadosInvalidosException {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new DadosInvalidosException("O campo \"" + campo + "\" deve conter um número inteiro.");
        }
    }

    public static int parseQuantidade(String texto) throws QuantidadeInvalidaException {
        try {
            int q = Integer.parseInt(texto.trim());
            if (q <= 0) {
                throw new QuantidadeInvalidaException("A quantidade deve ser maior que zero.");
            }
            return q;
        } catch (NumberFormatException e) {
            throw new QuantidadeInvalidaException("Quantidade inválida: digite um número inteiro.");
        }
    }

    public static long parsePreco(String texto) throws DadosInvalidosException {
        String t = texto.replace("R$", "").trim();
        if (t.contains(",")) {
            t = t.replace(".", "").replace(",", ".");
        }
        if (!t.matches("-?(\\d{1,9}(\\.\\d*)?|\\.\\d+)")) {
            throw new DadosInvalidosException("O campo \"Preço\" deve conter um valor numérico (ex.: 49,90).");
        }
        String[] partes = t.replace("-", "").split("\\.");
        String decimais = partes.length > 1 ? partes[1] : "";
        long centavos = (partes[0].isEmpty() ? 0 : Long.parseLong(partes[0])) * 100
                + Long.parseLong((decimais + "00").substring(0, 2));
        if (decimais.length() > 2 && decimais.charAt(2) >= '5') {
            centavos++;
        }
        return t.startsWith("-") ? -centavos : centavos;
    }

    public static String resumo(Compra c) {
        String linha = "-".repeat(62) + "\n";
        String texto = "COMPRA Nº " + idCompra(c.getId()) + "\n"
                + "Data/hora : " + c.getDataHora() + "\n"
                + "Comprador : " + c.getComprador() + "\n"
                + "Pagamento : " + c.getFormaPagamento() + "\n"
                + linha
                + String.format("%-26s %5s %14s %14s%n", "Produto", "Qtd", "Preço unit.", "Total")
                + linha;
        for (Item i : c.getItens()) {
            String nome = i.getNome().length() > 26 ? i.getNome().substring(0, 23) + "..." : i.getNome();
            texto += String.format("%-26s %5d %14s %14s%n", nome, i.getQuantidade(),
                    moeda(i.getPrecoUnitario()), moeda(i.getSubtotal()));
        }
        return texto + linha
                + String.format("%-47s %14s%n", "Subtotal:", moeda(c.getSubtotal()))
                + String.format("%-47s %14s%n", "Desconto:", "- " + moeda(c.getDesconto()))
                + String.format("%-47s %14s%n", "VALOR FINAL:", moeda(c.getValorFinal()));
    }
}
