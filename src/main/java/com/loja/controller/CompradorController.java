package com.loja.controller;

import com.loja.exception.CarrinhoVazioException;
import com.loja.exception.LojaException;
import com.loja.model.Carrinho;
import com.loja.model.Compra;
import com.loja.model.Produto;
import com.loja.model.Usuario;
import com.loja.pagamento.CartaoCredito;
import com.loja.pagamento.CartaoDebito;
import com.loja.pagamento.FormaPagamento;
import com.loja.pagamento.Pix;
import com.loja.service.CompraService;
import com.loja.service.ProdutoService;
import com.loja.util.Formatador;
import com.loja.view.Console;
import com.loja.view.LojaView;

public class CompradorController {
    private final Console console;
    private final ProdutoService produtoService;
    private final CompraService compraService;
    private final LojaView view;
    private final ContaController contaController;

    public CompradorController(Console console, ProdutoService produtoService, CompraService compraService,
                               ContaController contaController) {
        this.console = console;
        this.produtoService = produtoService;
        this.compraService = compraService;
        this.view = new LojaView(console);
        this.contaController = contaController;
    }

    public void executar(Usuario usuario) {
        String comprador = usuario.getLogin();
        Carrinho carrinho = new Carrinho();
        while (true) {
            console.tela("COMPRADOR: " + usuario.getNome());
            console.println("1 - Ver produtos disponíveis");
            console.println("2 - Adicionar produto ao carrinho");
            console.println("3 - Remover produto do carrinho");
            console.println("4 - Alterar quantidade de um produto");
            console.println("5 - Ver carrinho e subtotal");
            console.println("6 - Finalizar compra");
            console.println("7 - Meu histórico de compras");
            console.println("8 - Alterar minha senha");
            console.println("0 - Sair (logout)");
            int opcao = console.lerOpcao("Escolha: ", 0, 8);

            if (opcao == 0) {
                if (carrinho.estaVazio()) {
                    return;
                }
                console.tela("SAIR");
                if (console.confirmar("O carrinho possui itens que serão descartados. Sair")) {
                    return;
                }
                continue;
            }
            try {
                switch (opcao) {
                    case 1 -> {
                        console.tela("PRODUTOS DISPONÍVEIS");
                        view.produtos(produtoService.listarDisponiveis());
                    }
                    case 2 -> adicionar(carrinho);
                    case 3 -> remover(carrinho);
                    case 4 -> alterar(carrinho);
                    case 5 -> {
                        console.tela("MEU CARRINHO");
                        view.carrinho(carrinho);
                    }
                    case 6 -> finalizar(comprador, carrinho);
                    case 7 -> {
                        console.tela("MEU HISTÓRICO DE COMPRAS");
                        view.historico(compraService.listarCompras(comprador),
                                compraService.totalGasto(comprador));
                    }
                    case 8 -> contaController.alterarSenha(comprador);
                    default -> { }
                }
            } catch (LojaException e) {
                console.erro(e.getMessage());
            }
            console.pausar();
        }
    }

    private void adicionar(Carrinho carrinho) throws LojaException {
        console.tela("ADICIONAR AO CARRINHO");
        view.produtos(produtoService.listarDisponiveis());
        int id = Formatador.parseInteiro(console.ler("\nID do produto: "), "ID");
        Produto produto = produtoService.buscar(id);
        int quantidade = Formatador.parseQuantidade(console.ler("Quantidade: "));

        carrinho.adicionar(produto, quantidade);
        console.sucesso("Produto adicionado ao carrinho.");
    }

    private void remover(Carrinho carrinho) throws LojaException {
        console.tela("REMOVER DO CARRINHO");
        view.carrinho(carrinho);
        if (carrinho.estaVazio()) {
            return;
        }
        int id = Formatador.parseInteiro(console.ler("\nID do produto a remover: "), "ID");
        carrinho.remover(id);
        console.sucesso("Produto removido do carrinho.");
    }

    private void alterar(Carrinho carrinho) throws LojaException {
        console.tela("ALTERAR QUANTIDADE");
        view.carrinho(carrinho);
        if (carrinho.estaVazio()) {
            return;
        }
        int id = Formatador.parseInteiro(console.ler("\nID do produto: "), "ID");
        int quantidade = Formatador.parseQuantidade(console.ler("Nova quantidade: "));

        carrinho.alterarQuantidade(produtoService.buscar(id), quantidade);
        console.sucesso("Quantidade alterada.");
    }

    private void finalizar(String comprador, Carrinho carrinho) throws LojaException {
        if (carrinho.estaVazio()) {
            throw new CarrinhoVazioException();
        }
        console.tela("FINALIZAR COMPRA");
        view.carrinho(carrinho);

        int tipo = escolherTipoPagamento();
        if (tipo == 0) {
            console.println("Compra cancelada.");
            return;
        }

        while (true) {
            console.tela("PAGAMENTO");
            FormaPagamento forma = lerFormaPagamento(tipo);
            long subtotal = carrinho.getSubtotal();
            console.println();
            console.println("Subtotal....: " + Formatador.moeda(subtotal));
            console.println("Desconto....: - " + Formatador.moeda(forma.calcularDesconto(subtotal)));
            console.println("Valor final.: " + Formatador.moeda(forma.calcularValorFinal(subtotal)));
            if (!console.confirmar("Confirmar pagamento por " + forma.getNome())) {
                console.println("Compra cancelada.");
                return;
            }
            try {
                Compra compra = compraService.finalizarCompra(comprador, carrinho, forma);
                carrinho.limpar();
                console.tela("COMPRA CONCLUÍDA");
                console.sucesso("Compra concluída com sucesso!");
                view.resumo(compra);
                return;
            } catch (LojaException e) {
                console.erro(e.getMessage());
                if (!e.permiteNovaTentativa() || !console.confirmar("Deseja corrigir os dados e tentar novamente")) {
                    console.println("Compra não concluída. O estoque e o histórico não foram alterados.");
                    return;
                }
            }
        }
    }

    private int escolherTipoPagamento() {
        console.println("\nFormas de pagamento:");
        console.println("1 - Cartão de crédito (sem desconto)");
        console.println("2 - Cartão de débito (10% de desconto)");
        console.println("3 - Pix (5% de desconto)");
        console.println("0 - Cancelar");
        return console.lerOpcao("Escolha: ", 0, 3);
    }

    private FormaPagamento lerFormaPagamento(int tipo) {
        if (tipo == 3) {
            return new Pix(console.ler("Chave Pix: "));
        }

        String numero = console.ler("Número do cartão (16 dígitos): ");
        String titular = console.ler("Nome do titular: ");
        String validade = console.ler("Validade (MM/AA): ");
        String cvv = console.ler("CVV (3 dígitos): ");
        if (tipo == 1) {
            return new CartaoCredito(numero, titular, validade, cvv);
        }
        return new CartaoDebito(numero, titular, validade, cvv);
    }
}
