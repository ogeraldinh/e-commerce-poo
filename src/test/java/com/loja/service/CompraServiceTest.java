package com.loja.service;

import com.loja.exception.CarrinhoVazioException;
import com.loja.exception.DadosInvalidosException;
import com.loja.exception.EstoqueInsuficienteException;
import com.loja.exception.PagamentoRecusadoException;
import com.loja.exception.PersistenciaException;
import com.loja.exception.ProdutoNaoEncontradoException;
import com.loja.model.Carrinho;
import com.loja.model.Compra;
import com.loja.model.Produto;
import com.loja.pagamento.CartaoCredito;
import com.loja.pagamento.CartaoDebito;
import com.loja.pagamento.Pix;
import com.loja.repository.Repositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompraServiceTest {
    @TempDir
    File pasta;

    private Repositorio repositorio;
    private ProdutoService produtos;
    private CompraService compras;

    @BeforeEach
    void preparar() throws Exception {
        repositorio = new Repositorio(pasta);
        repositorio.inicializar();
        produtos = new ProdutoService(repositorio);
        produtos.cadastrar(1, "Mouse", 10000, 5);
        produtos.cadastrar(2, "Teclado", 5050, 3);
        compras = new CompraService(repositorio, produtos);
    }

    private Carrinho carrinhoComMouse(int quantidade) throws Exception {
        Carrinho carrinho = new Carrinho();
        carrinho.adicionar(produtos.buscar(1), quantidade);
        return carrinho;
    }

    @Test
    void compraComPixAplicaDescontoDe5PorCento() throws Exception {
        Compra compra = compras.finalizarCompra("ana", carrinhoComMouse(2), new Pix("ana@email.com"));

        assertEquals(20000, compra.getSubtotal());
        assertEquals(1000, compra.getDesconto());
        assertEquals(19000, compra.getValorFinal());
        assertEquals("Pix", compra.getFormaPagamento());
    }

    @Test
    void compraComDebitoAplicaDescontoDe10PorCento() throws Exception {
        Compra compra = compras.finalizarCompra("ana", carrinhoComMouse(2),
                new CartaoDebito("1234567890123456", "Ana", "12/99", "123"));

        assertEquals(2000, compra.getDesconto());
        assertEquals(18000, compra.getValorFinal());
    }

    @Test
    void compraComCreditoNaoTemDesconto() throws Exception {
        Compra compra = compras.finalizarCompra("ana", carrinhoComMouse(2),
                new CartaoCredito("1234567890123456", "Ana", "12/99", "123"));

        assertEquals(0, compra.getDesconto());
        assertEquals(20000, compra.getValorFinal());
    }

    @Test
    void compraConcluidaBaixaOEstoqueERegistraNoHistorico() throws Exception {
        compras.finalizarCompra("ana", carrinhoComMouse(2), new Pix("ana@email.com"));

        assertEquals(3, produtos.buscar(1).getQuantidade());
        assertEquals(1, compras.listarTodas().size());
    }

    @Test
    void compraConcluidaFicaGravadaEmArquivo() throws Exception {
        compras.finalizarCompra("ana", carrinhoComMouse(2), new Pix("ana@email.com"));

        Repositorio outraExecucao = new Repositorio(pasta);
        outraExecucao.inicializar();
        ProdutoService produtosRecarregados = new ProdutoService(outraExecucao);
        produtosRecarregados.carregar();
        CompraService comprasRecarregadas = new CompraService(outraExecucao, produtosRecarregados);
        comprasRecarregadas.carregar();

        assertEquals(3, produtosRecarregados.buscar(1).getQuantidade());
        assertEquals(1, comprasRecarregadas.listarTodas().size());
        assertEquals(19000, comprasRecarregadas.listarTodas().get(0).getValorFinal());
    }

    @Test
    void pagamentoRecusadoNaoAlteraEstoqueNemHistorico() throws Exception {
        Carrinho carrinho = carrinhoComMouse(2);

        assertThrows(PagamentoRecusadoException.class,
                () -> compras.finalizarCompra("ana", carrinho, new CartaoCredito("123", "Ana", "12/99", "123")));

        assertEquals(5, produtos.buscar(1).getQuantidade());
        assertTrue(compras.listarTodas().isEmpty());
    }

    @Test
    void falhaAoGravarNaoAlteraEstoqueNemHistorico() throws Exception {
        Repositorio quebrado = new Repositorio(pasta) {
            @Override
            public void registrarCompra(Compra compra, List<Produto> produtosAtualizados)
                    throws PersistenciaException {
                throw new PersistenciaException("disco cheio");
            }
        };
        CompraService comprasComDiscoQuebrado = new CompraService(quebrado, produtos);
        Carrinho carrinho = carrinhoComMouse(2);

        assertThrows(PersistenciaException.class,
                () -> comprasComDiscoQuebrado.finalizarCompra("ana", carrinho, new Pix("ana@email.com")));

        assertEquals(5, produtos.buscar(1).getQuantidade());
        assertTrue(comprasComDiscoQuebrado.listarTodas().isEmpty());
    }

    @Test
    void carrinhoVazioNaoPodeSerFinalizado() {
        assertThrows(CarrinhoVazioException.class,
                () -> compras.finalizarCompra("ana", new Carrinho(), new Pix("ana@email.com")));
    }

    @Test
    void compradorEmBrancoEFormaDePagamentoNulaSaoRecusados() throws Exception {
        Carrinho carrinho = carrinhoComMouse(1);

        assertThrows(DadosInvalidosException.class,
                () -> compras.finalizarCompra("  ", carrinho, new Pix("ana@email.com")));
        assertThrows(DadosInvalidosException.class, () -> compras.finalizarCompra("ana", carrinho, null));
    }

    @Test
    void estoqueEConferidoDeNovoNaFinalizacao() throws Exception {
        Carrinho carrinho = carrinhoComMouse(3);
        produtos.editar(1, "Mouse", 10000, 1);

        assertThrows(EstoqueInsuficienteException.class,
                () -> compras.finalizarCompra("ana", carrinho, new Pix("ana@email.com")));

        assertEquals(1, produtos.buscar(1).getQuantidade());
        assertTrue(compras.listarTodas().isEmpty());
    }

    @Test
    void produtoRemovidoDepoisDeIrParaOCarrinhoImpedeACompra() throws Exception {
        Carrinho carrinho = carrinhoComMouse(1);
        produtos.remover(1);

        assertThrows(ProdutoNaoEncontradoException.class,
                () -> compras.finalizarCompra("ana", carrinho, new Pix("ana@email.com")));
    }

    @Test
    void idsDasComprasSaoSequenciais() throws Exception {
        Compra primeira = compras.finalizarCompra("ana", carrinhoComMouse(1), new Pix("ana@email.com"));
        Compra segunda = compras.finalizarCompra("ana", carrinhoComMouse(1), new Pix("ana@email.com"));

        assertEquals(1, primeira.getId());
        assertEquals(2, segunda.getId());
    }

    @Test
    void historicoETotaisSaoPorCompradorSemDiferenciarMaiusculas() throws Exception {
        compras.finalizarCompra("Ana", carrinhoComMouse(1), new Pix("ana@email.com"));
        compras.finalizarCompra("ana", carrinhoComMouse(1), new Pix("ana@email.com"));
        compras.finalizarCompra("bruno", carrinhoComMouse(1), new Pix("bruno@email.com"));

        assertEquals(2, compras.listarCompras("ANA").size());
        assertEquals(19000, compras.totalGasto("ana"));
        assertEquals(28500, compras.totalVendas());
    }

    @Test
    void precoDoHistoricoNaoMudaQuandoOProdutoEEditado() throws Exception {
        compras.finalizarCompra("ana", carrinhoComMouse(1), new Pix("ana@email.com"));

        produtos.editar(1, "Mouse", 99999, 4);

        assertEquals(10000, compras.listarTodas().get(0).getItens().get(0).getPrecoUnitario());
    }
}
