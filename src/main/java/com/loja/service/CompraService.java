package com.loja.service;

import com.loja.exception.CarrinhoVazioException;
import com.loja.exception.DadosInvalidosException;
import com.loja.exception.EstoqueInsuficienteException;
import com.loja.exception.LojaException;
import com.loja.exception.PersistenciaException;
import com.loja.model.Carrinho;
import com.loja.model.Compra;
import com.loja.model.Item;
import com.loja.model.Produto;
import com.loja.pagamento.FormaPagamento;
import com.loja.repository.Repositorio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CompraService {
    private final Repositorio repositorio;
    private final ProdutoService produtoService;
    private List<Compra> compras = new ArrayList<>();

    public CompraService(Repositorio repositorio, ProdutoService produtoService) {
        this.repositorio = repositorio;
        this.produtoService = produtoService;
    }

    public void carregar() throws PersistenciaException {
        this.compras = repositorio.carregarCompras();
    }

    public Compra finalizarCompra(String comprador, Carrinho carrinho, FormaPagamento forma) throws LojaException {
        if (carrinho == null || carrinho.estaVazio()) {
            throw new CarrinhoVazioException();
        }
        if (comprador == null || comprador.isBlank()) {
            throw new DadosInvalidosException("Identificação do comprador é obrigatória.");
        }
        if (forma == null) {
            throw new DadosInvalidosException("Selecione uma forma de pagamento.");
        }

        List<Produto> novoCatalogo = produtoService.copiaDoCatalogo();
        List<Produto> alterados = new ArrayList<>();
        List<Item> itens = carrinho.getItens();
        long subtotal = 0;
        for (Item item : itens) {
            Produto atual = produtoService.buscar(item.getProdutoId());
            if (item.getQuantidade() > atual.getQuantidade()) {
                throw new EstoqueInsuficienteException(atual.getNome(), item.getQuantidade(), atual.getQuantidade());
            }
            Produto reduzido = atual.comQuantidade(atual.getQuantidade() - item.getQuantidade());
            novoCatalogo.set(novoCatalogo.indexOf(atual), reduzido);
            alterados.add(reduzido);
            subtotal += item.getSubtotal();
        }

        long desconto = forma.calcularDesconto(subtotal);
        long valorFinal = forma.calcularValorFinal(subtotal);
        forma.processar(valorFinal);

        Compra compra = new Compra(proximoId(), agora(), comprador.trim(), itens, forma.getNome(),
                subtotal, desconto, valorFinal);
        repositorio.registrarCompra(compra, novoCatalogo);

        produtoService.aplicarEstoqueGravado(alterados);
        compras.add(compra);
        return compra;
    }

    public List<Compra> listarCompras(String comprador) {
        List<Compra> doComprador = new ArrayList<>();
        for (Compra c : compras) {
            if (c.getComprador().equalsIgnoreCase(comprador == null ? "" : comprador.trim())) {
                doComprador.add(c);
            }
        }
        return doComprador;
    }

    public long totalGasto(String comprador) {
        return somar(listarCompras(comprador));
    }

    public List<Compra> listarTodas() {
        return new ArrayList<>(compras);
    }

    public long totalVendas() {
        return somar(compras);
    }

    private static long somar(List<Compra> lista) {
        long soma = 0;
        for (Compra c : lista) {
            soma += c.getValorFinal();
        }
        return soma;
    }

    private int proximoId() {
        int maior = 0;
        for (Compra c : compras) {
            maior = Math.max(maior, c.getId());
        }
        return maior + 1;
    }

    private static String agora() {
        LocalDateTime t = LocalDateTime.now();
        return String.format("%02d/%02d/%d %02d:%02d:%02d", t.getDayOfMonth(), t.getMonthValue(), t.getYear(),
                t.getHour(), t.getMinute(), t.getSecond());
    }
}
