package com.loja.controller;

import com.loja.exception.LojaException;
import com.loja.model.Produto;
import com.loja.model.Usuario;
import com.loja.service.CompraService;
import com.loja.service.ProdutoService;
import com.loja.util.Formatador;
import com.loja.view.Console;
import com.loja.view.LojaView;

public class AdminController {
    private final Console console;
    private final ProdutoService produtoService;
    private final CompraService compraService;
    private final LojaView view;
    private final ContaController contaController;

    public AdminController(Console console, ProdutoService produtoService, CompraService compraService,
                           ContaController contaController) {
        this.console = console;
        this.produtoService = produtoService;
        this.compraService = compraService;
        this.view = new LojaView(console);
        this.contaController = contaController;
    }

    public void executar(Usuario usuario) {
        while (true) {
            console.tela("ADMINISTRADOR: " + usuario.getNome());
            console.println("1 - Listar produtos");
            console.println("2 - Consultar produto por ID");
            console.println("3 - Cadastrar produto");
            console.println("4 - Editar produto");
            console.println("5 - Remover produto");
            console.println("6 - Vendas realizadas");
            console.println("7 - Gerenciar usuários");
            console.println("8 - Alterar minha senha");
            console.println("0 - Sair (logout)");
            int opcao = console.lerOpcao("Escolha: ", 0, 8);
            if (opcao == 0) {
                return;
            }
            if (opcao == 7) {
                contaController.menuUsuarios(usuario.getLogin());
                continue;
            }
            try {
                switch (opcao) {
                    case 1 -> {
                        console.tela("PRODUTOS CADASTRADOS");
                        view.produtos(produtoService.listar());
                    }
                    case 2 -> consultar();
                    case 3 -> cadastrar();
                    case 4 -> editar();
                    case 5 -> remover();
                    case 6 -> {
                        console.tela("VENDAS REALIZADAS");
                        view.vendas(compraService.listarTodas(), compraService.totalVendas());
                    }
                    case 8 -> contaController.alterarSenha(usuario.getLogin());
                    default -> { }
                }
            } catch (LojaException e) {
                console.erro(e.getMessage());
            }
            console.pausar();
        }
    }

    private void consultar() throws LojaException {
        console.tela("CONSULTAR PRODUTO");
        int id = Formatador.parseInteiro(console.ler("ID do produto: "), "ID");
        view.produto(produtoService.buscar(id));
    }

    private void cadastrar() throws LojaException {
        console.tela("CADASTRAR PRODUTO");
        int id = Formatador.parseInteiro(console.ler("ID: "), "ID");
        String nome = console.ler("Nome: ");
        long preco = Formatador.parsePreco(console.ler("Preço (ex.: 49,90): "));
        int quantidade = Formatador.parseInteiro(console.ler("Quantidade em estoque: "), "Quantidade");

        produtoService.cadastrar(id, nome, preco, quantidade);
        console.sucesso("Produto cadastrado com sucesso.");
    }

    private void editar() throws LojaException {
        console.tela("EDITAR PRODUTO");
        int id = Formatador.parseInteiro(console.ler("ID do produto a editar: "), "ID");
        Produto atual = produtoService.buscar(id);
        console.println("(Pressione ENTER para manter o valor atual)");

        String nome = console.ler("Nome [" + atual.getNome() + "]: ");
        String preco = console.ler("Preço [" + Formatador.moeda(atual.getPreco()) + "]: ");
        String qtd = console.ler("Estoque [" + atual.getQuantidade() + "]: ");

        produtoService.editar(id,
                nome.isEmpty() ? atual.getNome() : nome,
                preco.isEmpty() ? atual.getPreco() : Formatador.parsePreco(preco),
                qtd.isEmpty() ? atual.getQuantidade() : Formatador.parseInteiro(qtd, "Estoque"));
        console.sucesso("Produto atualizado com sucesso.");
    }

    private void remover() throws LojaException {
        console.tela("REMOVER PRODUTO");
        int id = Formatador.parseInteiro(console.ler("ID do produto a remover: "), "ID");
        Produto p = produtoService.buscar(id);
        if (console.confirmar("Remover \"" + p.getNome() + "\"? As compras já realizadas não serão afetadas")) {
            produtoService.remover(id);
            console.sucesso("Produto removido.");
        } else {
            console.println("Operação cancelada.");
        }
    }
}
