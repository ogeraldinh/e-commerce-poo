package com.loja.repository;

import com.loja.ArquivosTeste;
import com.loja.exception.PersistenciaException;
import com.loja.model.Compra;
import com.loja.model.Item;
import com.loja.model.Perfil;
import com.loja.model.Produto;
import com.loja.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositorioTest {
    @TempDir
    File pasta;

    private Repositorio repositorio;

    @BeforeEach
    void preparar() {
        repositorio = new Repositorio(pasta);
    }

    private Compra umaCompra(int id) {
        Item mouse = new Item(1, "Mouse", 2, 10000);
        Item teclado = new Item(2, "Teclado", 1, 5050);
        return new Compra(id, "15/11/2026 10:30:00", "ana", List.of(mouse, teclado), "Pix", 25050, 1252, 23798);
    }

    @Test
    void primeiraExecucaoCriaOsArquivosESegundaNaoEPrimeira() throws Exception {
        assertTrue(repositorio.inicializar());

        assertTrue(new File(pasta, "produtos.txt").exists());
        assertTrue(new File(pasta, "compras.txt").exists());
        assertTrue(new File(pasta, "usuarios.txt").exists());
        assertFalse(new Repositorio(pasta).inicializar());
    }

    @Test
    void produtosGravadosSaoLidosDeVolta() throws Exception {
        repositorio.inicializar();
        repositorio.salvarProdutos(List.of(
                new Produto(1, "Mouse; sem fio | \"X\" ção", 5990, 3),
                new Produto(2, "Teclado", 24900, 0)));

        List<Produto> lidos = repositorio.carregarProdutos();

        assertEquals(2, lidos.size());
        assertEquals("Mouse; sem fio | \"X\" ção", lidos.get(0).getNome());
        assertEquals(5990, lidos.get(0).getPreco());
        assertEquals(3, lidos.get(0).getQuantidade());
        assertEquals(0, lidos.get(1).getQuantidade());
    }

    @Test
    void usuariosGravadosSaoLidosDeVolta() throws Exception {
        repositorio.inicializar();
        repositorio.salvarUsuarios(List.of(new Usuario("ana", "Ana Ção", Perfil.COMPRADOR, "salt", "hash")));

        List<Usuario> lidos = repositorio.carregarUsuarios();

        assertEquals(1, lidos.size());
        assertEquals("ana", lidos.get(0).getLogin());
        assertEquals("Ana Ção", lidos.get(0).getNome());
        assertEquals(Perfil.COMPRADOR, lidos.get(0).getPerfil());
        assertTrue(lidos.get(0).isAtivo());
    }

    @Test
    void usuarioInativoEhGravadoELidoDeVolta() throws Exception {
        repositorio.inicializar();
        repositorio.salvarUsuarios(List.of(new Usuario("ana", "Ana", Perfil.COMPRADOR, "salt", "hash", false)));

        assertFalse(repositorio.carregarUsuarios().get(0).isAtivo());
        assertTrue(ArquivosTeste.ler(new File(pasta, "usuarios.txt")).contains("\tfalse"));
    }

    @Test
    void cadastroAntigoComCincoCamposContinuaAtivo() throws Exception {
        repositorio.inicializar();
        ArquivosTeste.escrever(new File(pasta, "usuarios.txt"), "ana\tAna\tCOMPRADOR\tsalt\thash\n");

        List<Usuario> lidos = repositorio.carregarUsuarios();

        assertEquals(1, lidos.size());
        assertTrue(lidos.get(0).isAtivo());
    }

    @Test
    void estadoInvalidoNoArquivoDeUsuariosEhRecusado() throws Exception {
        repositorio.inicializar();
        ArquivosTeste.escrever(new File(pasta, "usuarios.txt"),
                "ana\tAna\tCOMPRADOR\tsalt\thash\tindefinido\n");

        assertThrows(PersistenciaException.class, () -> repositorio.carregarUsuarios());
    }

    @Test
    void comprasPermanecemDepoisDeDesativarOUsuario() throws Exception {
        repositorio.inicializar();
        repositorio.salvarProdutos(List.of(new Produto(1, "Mouse", 10000, 5)));
        repositorio.registrarCompra(umaCompra(1), List.of(new Produto(1, "Mouse", 10000, 3)));
        repositorio.salvarUsuarios(List.of(new Usuario("ana", "Ana", Perfil.COMPRADOR, "salt", "hash", false)));

        assertEquals(1, repositorio.carregarCompras().size());
        assertEquals("ana", repositorio.carregarCompras().get(0).getComprador());
        assertFalse(repositorio.carregarUsuarios().get(0).isAtivo());
    }

    @Test
    void registrarCompraGravaACompraEOEstoqueNovo() throws Exception {
        repositorio.inicializar();
        repositorio.salvarProdutos(List.of(new Produto(1, "Mouse", 10000, 5)));

        repositorio.registrarCompra(umaCompra(1), List.of(new Produto(1, "Mouse", 10000, 3)));

        List<Compra> compras = repositorio.carregarCompras();
        assertEquals(1, compras.size());
        assertEquals(2, compras.get(0).getItens().size());
        assertEquals("Teclado", compras.get(0).getItens().get(1).getNome());
        assertEquals(23798, compras.get(0).getValorFinal());
        assertEquals(3, repositorio.carregarProdutos().get(0).getQuantidade());
    }

    @Test
    void variasComprasSaoLidasCadaUmaComSeusItens() throws Exception {
        repositorio.inicializar();
        repositorio.salvarProdutos(List.of(new Produto(1, "Mouse", 10000, 5)));

        repositorio.registrarCompra(umaCompra(1), List.of(new Produto(1, "Mouse", 10000, 4)));
        Compra segunda = new Compra(2, "16/11/2026 09:00:00", "bruno", List.of(new Item(1, "Mouse", 1, 10000)),
                "Cartão de débito", 10000, 1000, 9000);
        repositorio.registrarCompra(segunda, List.of(new Produto(1, "Mouse", 10000, 3)));

        List<Compra> compras = repositorio.carregarCompras();
        assertEquals(2, compras.size());
        assertEquals(2, compras.get(0).getItens().size());
        assertEquals(1, compras.get(1).getItens().size());
        assertEquals("bruno", compras.get(1).getComprador());
    }

    @Test
    void naoSobramArquivosTemporariosDepoisDeUmaCompra() throws Exception {
        repositorio.inicializar();
        repositorio.salvarProdutos(List.of(new Produto(1, "Mouse", 10000, 5)));

        repositorio.registrarCompra(umaCompra(1), List.of(new Produto(1, "Mouse", 10000, 3)));

        assertFalse(new File(pasta, "transacao.pendente").exists());
        assertFalse(new File(pasta, "produtos.txt.bak").exists());
        assertFalse(new File(pasta, "compras.txt.bak").exists());
        assertFalse(new File(pasta, "produtos.txt.tmp").exists());
        assertFalse(new File(pasta, "compras.txt.tmp").exists());
    }

    @Test
    void quedaNoMeioDaCompraRestauraOsArquivosAntigos() throws Exception {
        repositorio.inicializar();
        repositorio.salvarProdutos(List.of(new Produto(1, "Mouse", 10000, 5)));
        String produtosAntes = ArquivosTeste.ler(new File(pasta, "produtos.txt"));
        String comprasAntes = ArquivosTeste.ler(new File(pasta, "compras.txt"));

        ArquivosTeste.escrever(new File(pasta, "produtos.txt.bak"), produtosAntes);
        ArquivosTeste.escrever(new File(pasta, "compras.txt.bak"), comprasAntes);
        ArquivosTeste.escrever(new File(pasta, "transacao.pendente"), "pendente");
        ArquivosTeste.escrever(new File(pasta, "produtos.txt"), "1\tMouse\t10000\t1\n");
        ArquivosTeste.escrever(new File(pasta, "compras.txt"), "");

        new Repositorio(pasta).inicializar();

        assertEquals(produtosAntes, ArquivosTeste.ler(new File(pasta, "produtos.txt")));
        assertEquals(comprasAntes, ArquivosTeste.ler(new File(pasta, "compras.txt")));
        assertFalse(new File(pasta, "transacao.pendente").exists());
        assertFalse(new File(pasta, "produtos.txt.bak").exists());
    }

    @Test
    void arquivoRealAusenteComTmpCompletoEhRecuperado() throws Exception {
        repositorio.inicializar();
        repositorio.salvarUsuarios(List.of(new Usuario("ana", "Ana", Perfil.COMPRADOR, "salt", "hash")));
        File usuarios = new File(pasta, "usuarios.txt");
        String conteudo = ArquivosTeste.ler(usuarios);

        ArquivosTeste.escrever(new File(pasta, "usuarios.txt.tmp"), conteudo);
        assertTrue(usuarios.delete());
        new Repositorio(pasta).inicializar();

        assertEquals(conteudo, ArquivosTeste.ler(usuarios));
    }

    @Test
    void arquivoDeProdutosCorrompidoInformaALinha() throws Exception {
        repositorio.inicializar();
        ArquivosTeste.escrever(new File(pasta, "produtos.txt"), "linha quebrada\n");

        PersistenciaException erro = assertThrows(PersistenciaException.class, () -> repositorio.carregarProdutos());

        assertTrue(erro.getMessage().contains("linha 1"));
    }

    @Test
    void linhaDeProdutoComCampoSobrandoEhRecusada() throws Exception {
        repositorio.inicializar();
        ArquivosTeste.escrever(new File(pasta, "produtos.txt"), "1\tMouse\t10000\t5\tsobrando\n");

        assertThrows(PersistenciaException.class, () -> repositorio.carregarProdutos());
    }

    @Test
    void arquivoDeComprasCorrompidoEhRecusado() throws Exception {
        repositorio.inicializar();
        ArquivosTeste.escrever(new File(pasta, "compras.txt"), "I\t1\tMouse\t1\t100\n");

        assertThrows(PersistenciaException.class, () -> repositorio.carregarCompras());
    }
}
