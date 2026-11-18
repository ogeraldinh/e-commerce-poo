package com.loja.controller;

import com.loja.exception.AutenticacaoException;
import com.loja.model.Perfil;
import com.loja.model.Usuario;
import com.loja.service.CompraService;
import com.loja.service.ProdutoService;
import com.loja.service.UsuarioService;
import com.loja.view.Console;

public class MainController {
    private static final int MAX_TENTATIVAS = 3;

    private final Console console;
    private final UsuarioService usuarioService;
    private final ContaController conta;
    private final AdminController admin;
    private final CompradorController comprador;

    public MainController(Console console, ProdutoService produtoService, CompraService compraService,
                          UsuarioService usuarioService) {
        this.console = console;
        this.usuarioService = usuarioService;
        this.conta = new ContaController(console, usuarioService);
        this.admin = new AdminController(console, produtoService, compraService, conta);
        this.comprador = new CompradorController(console, produtoService, compraService, conta);
    }

    public void executar() {
        while (true) {
            console.tela("LOJA VIRTUAL");
            console.println("1 - Entrar");
            console.println("2 - Criar Conta");
            console.println("0 - Sair");
            int opcao = console.lerOpcao("Escolha: ", 0, 2);

            switch (opcao) {
                case 1 -> entrar();
                case 2 -> {
                    conta.criarContaComprador();
                    console.pausar();
                }
                default -> {
                    console.println("Até logo!");
                    return;
                }
            }
        }
    }

    private void entrar() {
        console.tela("LOGIN");
        for (int tentativa = 1; tentativa <= MAX_TENTATIVAS; tentativa++) {
            String login = console.ler("Login: ");
            String senha = console.lerSenha("Senha: ");
            try {
                Usuario usuario = usuarioService.autenticar(login, senha);
                if (usuario.getPerfil() == Perfil.ADMINISTRADOR) {
                    admin.executar(usuario);
                } else {
                    comprador.executar(usuario);
                }
                return;
            } catch (AutenticacaoException e) {
                console.erro(e.getMessage() + " (tentativa " + tentativa + " de " + MAX_TENTATIVAS + ")");
            }
        }
        console.aviso("Número máximo de tentativas excedido. Voltando ao menu inicial.");
        console.pausar();
    }
}
