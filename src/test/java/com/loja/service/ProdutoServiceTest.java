package com.loja.service;

import com.loja.exception.DadosInvalidosException;
import com.loja.exception.PersistenciaException;
import com.loja.exception.ProdutoNaoEncontradoException;
import com.loja.model.Produto;
import com.loja.repository.Repositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProdutoServiceTest {
    @TempDir
    File pasta;

    private Repositorio repositorio;
    private ProdutoService produtos;

    @BeforeEach
    void preparar() throws Exception {
        repositorio = new Repositorio(pasta);
        repositorio.inicializar();
        produtos = new ProdutoService(repositorio);
    }

    @Test
    void listaFicaOrdenadaPorIdMesmoCadastrandoForaDeOrdem() throws Exception {
        produtos.cadastrar(5, "E", 100, 1);
        produtos.cadastrar(3, "C", 100, 1);
        produtos.cadastrar(9, "I", 100, 1);

        List<Produto> lista = produtos.listar();

        assertEquals(3, lista.get(0).getId());
        assertEquals(5, lista.get(1).getId());
        assertEquals(9, lista.get(2).getId());
    }

    @Test
    void naoPermiteIdDuplicado() throws Exception {
        produtos.cadastrar(1, "Mouse", 100, 1);

        assertThrows(DadosInvalidosException.class, () -> produtos.cadastrar(1, "Outro", 200, 2));
        assertEquals(1, produtos.listar().size());
    }

    @Test
    void editarTrocaOsDadosDoProduto() throws Exception {
        produtos.cadastrar(1, "Mouse", 100, 1);

        produtos.editar(1, "Mouse novo", 250, 7);

        assertEquals("Mouse novo", produtos.buscar(1).getNome());
        assertEquals(250, produtos.buscar(1).getPreco());
        assertEquals(7, produtos.buscar(1).getQuantidade());
    }

    @Test
    void removerTiraOProdutoDaLista() throws Exception {
        produtos.cadastrar(1, "Mouse", 100, 1);

        produtos.remover(1);

        assertEquals(0, produtos.listar().size());
        assertThrows(ProdutoNaoEncontradoException.class, () -> produtos.buscar(1));
    }

    @Test
    void buscarOuEditarProdutoInexistenteDaErro() {
        assertThrows(ProdutoNaoEncontradoException.class, () -> produtos.buscar(99));
        assertThrows(ProdutoNaoEncontradoException.class, () -> produtos.editar(99, "X", 100, 1));
        assertThrows(ProdutoNaoEncontradoException.class, () -> produtos.remover(99));
    }

    @Test
    void produtosSemEstoqueNaoApareceNosDisponiveis() throws Exception {
        produtos.cadastrar(1, "Com estoque", 100, 2);
        produtos.cadastrar(2, "Sem estoque", 100, 0);

        assertEquals(2, produtos.listar().size());
        assertEquals(1, produtos.listarDisponiveis().size());
        assertEquals("Com estoque", produtos.listarDisponiveis().get(0).getNome());
    }

    @Test
    void cadastroFicaGravadoEmArquivo() throws Exception {
        produtos.cadastrar(1, "Mouse", 5990, 3);

        ProdutoService outraExecucao = new ProdutoService(new Repositorio(pasta));
        outraExecucao.carregar();

        assertEquals("Mouse", outraExecucao.buscar(1).getNome());
        assertEquals(5990, outraExecucao.buscar(1).getPreco());
    }

    @Test
    void seAGravacaoFalharAListaEmMemoriaNaoMuda() throws Exception {
        produtos.cadastrar(1, "Mouse", 100, 1);
        Repositorio quebrado = new Repositorio(pasta) {
            @Override
            public void salvarProdutos(List<Produto> lista) throws PersistenciaException {
                throw new PersistenciaException("disco cheio");
            }
        };
        ProdutoService comDiscoQuebrado = new ProdutoService(quebrado);
        comDiscoQuebrado.carregar();

        assertThrows(PersistenciaException.class, () -> comDiscoQuebrado.cadastrar(2, "Teclado", 200, 1));
        assertThrows(PersistenciaException.class, () -> comDiscoQuebrado.remover(1));

        assertEquals(1, comDiscoQuebrado.listar().size());
        assertEquals("Mouse", comDiscoQuebrado.buscar(1).getNome());
    }
}
