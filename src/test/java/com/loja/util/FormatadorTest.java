package com.loja.util;

import com.loja.exception.DadosInvalidosException;
import com.loja.exception.QuantidadeInvalidaException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FormatadorTest {
    @Test
    void precoComVirgulaOuPontoViraCentavos() throws Exception {
        assertEquals(1250, Formatador.parsePreco("12,50"));
        assertEquals(1250, Formatador.parsePreco("12.5"));
        assertEquals(1000, Formatador.parsePreco("10"));
    }

    @Test
    void precoComMilharESimboloDeReal() throws Exception {
        assertEquals(123456, Formatador.parsePreco("1.234,56"));
        assertEquals(1000, Formatador.parsePreco("R$ 10"));
    }

    @Test
    void precoComMaisDeDuasCasasArredondaParaCima() throws Exception {
        assertEquals(101, Formatador.parsePreco("1.005"));
        assertEquals(123, Formatador.parsePreco("1.234"));
    }

    @Test
    void precoNegativoMantemOSinal() throws Exception {
        assertEquals(-100, Formatador.parsePreco("-1"));
    }

    @Test
    void precoInvalidoDaErro() {
        assertThrows(DadosInvalidosException.class, () -> Formatador.parsePreco("abc"));
        assertThrows(DadosInvalidosException.class, () -> Formatador.parsePreco(""));
    }

    @Test
    void moedaFormataComMilharesEVirgula() {
        assertEquals("R$ 0,00", Formatador.moeda(0));
        assertEquals("R$ 59,90", Formatador.moeda(5990));
        assertEquals("R$ 1.234,56", Formatador.moeda(123456));
        assertEquals("R$ 1.000.000,00", Formatador.moeda(100000000));
    }

    @Test
    void moedaNegativaTemSinalAntesDoSimbolo() {
        assertEquals("-R$ 1,50", Formatador.moeda(-150));
    }

    @Test
    void quantidadeValidaEInteiroPositivo() throws Exception {
        assertEquals(3, Formatador.parseQuantidade("3"));
        assertEquals(3, Formatador.parseQuantidade("  3 "));
    }

    @Test
    void quantidadeZeroNegativaOuTextoDaErro() {
        assertThrows(QuantidadeInvalidaException.class, () -> Formatador.parseQuantidade("0"));
        assertThrows(QuantidadeInvalidaException.class, () -> Formatador.parseQuantidade("-2"));
        assertThrows(QuantidadeInvalidaException.class, () -> Formatador.parseQuantidade("abc"));
    }

    @Test
    void inteiroInvalidoDaErro() {
        assertThrows(DadosInvalidosException.class, () -> Formatador.parseInteiro("x", "ID"));
    }

    @Test
    void idDaCompraTemCincoDigitos() {
        assertEquals("00007", Formatador.idCompra(7));
    }
}
