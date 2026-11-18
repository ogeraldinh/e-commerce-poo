package com.loja.pagamento;

import com.loja.exception.PagamentoRecusadoException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PagamentoTest {
    private static final String NUMERO = "1234567890123456";

    @Test
    void creditoNaoTemDesconto() {
        FormaPagamento credito = new CartaoCredito(NUMERO, "Ana", "12/99", "123");

        assertEquals(0, credito.calcularDesconto(10000));
        assertEquals(10000, credito.calcularValorFinal(10000));
    }

    @Test
    void debitoTem10PorCentoDeDesconto() {
        FormaPagamento debito = new CartaoDebito(NUMERO, "Ana", "12/99", "123");

        assertEquals(1000, debito.calcularDesconto(10000));
        assertEquals(9000, debito.calcularValorFinal(10000));
    }

    @Test
    void pixTem5PorCentoDeDesconto() {
        FormaPagamento pix = new Pix("ana@email.com");

        assertEquals(500, pix.calcularDesconto(10000));
        assertEquals(9500, pix.calcularValorFinal(10000));
    }

    @Test
    void descontoArredondaMeioCentavoParaCima() {
        assertEquals(6, new Pix("ana@email.com").calcularDesconto(110));
        assertEquals(11, new CartaoDebito(NUMERO, "Ana", "12/99", "123").calcularDesconto(105));
    }

    @Test
    void cadaFormaTemOSeuNome() {
        assertEquals("Pix", new Pix("ana@email.com").getNome());
        assertEquals("Cartão de débito", new CartaoDebito(NUMERO, "Ana", "12/99", "123").getNome());
        assertEquals("Cartão de crédito", new CartaoCredito(NUMERO, "Ana", "12/99", "123").getNome());
    }

    @Test
    void cartaoValidoEAprovado() {
        FormaPagamento cartao = new CartaoCredito("1234 5678 9012 3456", "Ana Souza", "12/99", "123");

        assertDoesNotThrow(() -> cartao.processar(10000));
    }

    @Test
    void cartaoComNumeroForaDos16DigitosEhRecusado() {
        FormaPagamento cartao = new CartaoCredito("123", "Ana", "12/99", "123");

        PagamentoRecusadoException erro = assertThrows(PagamentoRecusadoException.class, () -> cartao.processar(10000));
        assertTrue(erro.getMessage().contains("16 dígitos"));
    }

    @Test
    void cartaoComNumeroDe15DigitosEhRecusado() {
        FormaPagamento cartao = new CartaoCredito("123456789012345", "Ana", "12/99", "123");

        assertThrows(PagamentoRecusadoException.class, () -> cartao.processar(10000));
    }

    @Test
    void cartaoQueVenceNoMesAtualAindaEhValido() {
        LocalDateTime agora = LocalDateTime.now();
        String validade = String.format("%02d/%02d", agora.getMonthValue(), agora.getYear() % 100);
        FormaPagamento cartao = new CartaoCredito(NUMERO, "Ana", validade, "123");

        assertDoesNotThrow(() -> cartao.processar(10000));
    }

    @Test
    void cartaoVencidoEhRecusado() {
        FormaPagamento cartao = new CartaoCredito(NUMERO, "Ana", "01/20", "123");

        PagamentoRecusadoException erro = assertThrows(PagamentoRecusadoException.class, () -> cartao.processar(10000));
        assertTrue(erro.getMessage().contains("vencido"));
    }

    @Test
    void cartaoComValidadeMalEscritaEhRecusado() {
        assertThrows(PagamentoRecusadoException.class,
                () -> new CartaoCredito(NUMERO, "Ana", "13/30", "123").processar(10000));
        assertThrows(PagamentoRecusadoException.class,
                () -> new CartaoCredito(NUMERO, "Ana", "1230", "123").processar(10000));
    }

    @Test
    void cartaoComCvvInvalidoOuSemTitularEhRecusado() {
        assertThrows(PagamentoRecusadoException.class,
                () -> new CartaoCredito(NUMERO, "Ana", "12/99", "12").processar(10000));
        assertThrows(PagamentoRecusadoException.class,
                () -> new CartaoCredito(NUMERO, "  ", "12/99", "123").processar(10000));
    }

    @Test
    void pixComChaveCurtaEhRecusadoEChaveValidaEhAprovada() {
        assertThrows(PagamentoRecusadoException.class, () -> new Pix("abc").processar(10000));
        assertDoesNotThrow(() -> new Pix("ana@email.com").processar(10000));
    }

    @Test
    void valorZeroEhRecusadoMesmoComDadosValidos() {
        assertThrows(PagamentoRecusadoException.class, () -> new Pix("ana@email.com").processar(0));
    }
}
