package com.loja.model;

import com.loja.exception.DadosInvalidosException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProdutoTest {
    @Test
    void produtoValidoGuardaOsDados() throws Exception {
        Produto p = new Produto(1, "  Mouse  ", 5990, 10);

        assertEquals("Mouse", p.getNome());
        assertEquals(5990, p.getPreco());
        assertEquals(10, p.getQuantidade());
    }

    @Test
    void naoAceitaPrecoNegativoOuZero() {
        assertThrows(DadosInvalidosException.class, () -> new Produto(1, "Mouse", -1, 10));
        assertThrows(DadosInvalidosException.class, () -> new Produto(1, "Mouse", 0, 10));
    }

    @Test
    void naoAceitaEstoqueNegativo() {
        assertThrows(DadosInvalidosException.class, () -> new Produto(1, "Mouse", 100, -1));
    }

    @Test
    void naoAceitaNomeVazioNemIdInvalido() {
        assertThrows(DadosInvalidosException.class, () -> new Produto(1, "   ", 100, 1));
        assertThrows(DadosInvalidosException.class, () -> new Produto(0, "Mouse", 100, 1));
    }

    @Test
    void estoqueZeroEPermitido() throws Exception {
        assertEquals(0, new Produto(1, "Mouse", 100, 0).getQuantidade());
    }
}
