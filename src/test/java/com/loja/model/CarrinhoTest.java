package com.loja.model;

import com.loja.exception.EstoqueInsuficienteException;
import com.loja.exception.ProdutoNaoEncontradoException;
import com.loja.exception.QuantidadeInvalidaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CarrinhoTest {
    private Produto mouse;
    private Produto teclado;
    private Carrinho carrinho;

    @BeforeEach
    void preparar() throws Exception {
        mouse = new Produto(1, "Mouse", 10000, 5);
        teclado = new Produto(2, "Teclado", 5050, 3);
        carrinho = new Carrinho();
    }

    @Test
    void adicionarOMesmoProdutoSomaAsQuantidades() throws Exception {
        carrinho.adicionar(mouse, 2);
        carrinho.adicionar(mouse, 1);

        assertEquals(1, carrinho.getItens().size());
        assertEquals(3, carrinho.getItens().get(0).getQuantidade());
    }

    @Test
    void subtotalSomaTodosOsItens() throws Exception {
        carrinho.adicionar(mouse, 2);
        carrinho.adicionar(teclado, 1);

        assertEquals(25050, carrinho.getSubtotal());
    }

    @Test
    void permiteAdicionarExatamenteOEstoqueDisponivel() throws Exception {
        carrinho.adicionar(mouse, 5);

        assertEquals(5, carrinho.getItens().get(0).getQuantidade());
    }

    @Test
    void naoPermiteQuantidadeAcimaDoEstoque() {
        assertThrows(EstoqueInsuficienteException.class, () -> carrinho.adicionar(mouse, 6));
    }

    @Test
    void naoPermiteSomarAcimaDoEstoqueEMantemOQueJaEstavaNoCarrinho() throws Exception {
        carrinho.adicionar(mouse, 3);

        assertThrows(EstoqueInsuficienteException.class, () -> carrinho.adicionar(mouse, 3));
        assertEquals(3, carrinho.getItens().get(0).getQuantidade());
    }

    @Test
    void naoPermiteQuantidadeZeroOuNegativa() {
        assertThrows(QuantidadeInvalidaException.class, () -> carrinho.adicionar(mouse, 0));
        assertThrows(QuantidadeInvalidaException.class, () -> carrinho.adicionar(mouse, -1));
    }

    @Test
    void alterarQuantidadeAtualizaOSubtotal() throws Exception {
        carrinho.adicionar(mouse, 2);

        carrinho.alterarQuantidade(mouse, 4);

        assertEquals(40000, carrinho.getSubtotal());
    }

    @Test
    void alterarQuantidadeTambemRespeitaOEstoque() throws Exception {
        carrinho.adicionar(mouse, 2);

        assertThrows(EstoqueInsuficienteException.class, () -> carrinho.alterarQuantidade(mouse, 6));
    }

    @Test
    void alterarOuRemoverItemQueNaoEstaNoCarrinhoDaErro() {
        assertThrows(ProdutoNaoEncontradoException.class, () -> carrinho.alterarQuantidade(mouse, 1));
        assertThrows(ProdutoNaoEncontradoException.class, () -> carrinho.remover(1));
    }

    @Test
    void removerOUnicoItemDeixaOCarrinhoVazio() throws Exception {
        carrinho.adicionar(mouse, 1);

        carrinho.remover(1);

        assertTrue(carrinho.estaVazio());
    }
}
