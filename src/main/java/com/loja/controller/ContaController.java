package com.loja.controller;

import com.loja.exception.DadosInvalidosException;
import com.loja.exception.LojaException;
import com.loja.model.Perfil;
import com.loja.service.UsuarioService;
import com.loja.view.Console;
import com.loja.view.LojaView;

public class ContaController {
    private final Console console;
    private final UsuarioService usuarioService;
    private final LojaView view;

    public ContaController(Console console, UsuarioService usuarioService) {
        this.console = console;
        this.usuarioService = usuarioService;
        this.view = new LojaView(console);
    }

    public void criarContaComprador() {
        cadastrar(Perfil.COMPRADOR, "CRIAR CONTA");
    }

    public void alterarSenha(String login) {
        console.tela("ALTERAR MINHA SENHA");
        try {
            String atual = console.lerSenha("Senha atual: ");
            String nova = console.lerSenha("Nova senha: ");
            String confirmacao = console.lerSenha("Confirme a nova senha: ");
            if (!nova.equals(confirmacao)) {
                throw new DadosInvalidosException("A confirmação não confere com a nova senha.");
            }
            usuarioService.alterarSenha(login, atual, nova);
            console.sucesso("Senha alterada com sucesso.");
        } catch (LojaException e) {
            console.erro(e.getMessage());
        }
    }

    public void menuUsuarios(String loginAdministrador) {
        while (true) {
            console.tela("GERENCIAR USUÁRIOS");
            console.println("1 - Listar usuários");
            console.println("2 - Cadastrar administrador");
            console.println("3 - Cadastrar comprador");
            console.println("4 - Desativar usuário");
            console.println("5 - Reativar usuário");
            console.println("0 - Voltar");
            int opcao = console.lerOpcao("Escolha: ", 0, 5);
            switch (opcao) {
                case 1 -> {
                    console.tela("USUÁRIOS CADASTRADOS");
                    view.usuarios(usuarioService.listar());
                }
                case 2 -> cadastrar(Perfil.ADMINISTRADOR, "CADASTRAR ADMINISTRADOR");
                case 3 -> cadastrar(Perfil.COMPRADOR, "CADASTRAR COMPRADOR");
                case 4 -> alterarSituacao(loginAdministrador, false);
                case 5 -> alterarSituacao(loginAdministrador, true);
                default -> {
                    return;
                }
            }
            console.pausar();
        }
    }

    private void alterarSituacao(String loginAdministrador, boolean ativo) {
        console.tela(ativo ? "REATIVAR USUÁRIO" : "DESATIVAR USUÁRIO");
        String login = console.ler("Login do usuário: ");
        String acao = ativo ? "Reativar" : "Desativar";
        if (!console.confirmar(acao + " a conta \"" + login + "\""
                + (ativo ? "?" : "? O histórico de compras será preservado"))) {
            console.println("Operação cancelada.");
            return;
        }
        try {
            String senhaAdministrador = ativo ? null : console.lerSenha("Confirme sua senha de administrador: ");
            usuarioService.alterarSituacao(loginAdministrador, senhaAdministrador, login, ativo);
            console.sucesso(ativo ? "Usuário reativado com sucesso." : "Usuário desativado com sucesso.");
        } catch (LojaException e) {
            console.erro(e.getMessage());
        }
    }

    private void cadastrar(Perfil perfil, String tituloTela) {
        console.tela(tituloTela);
        try {
            String login = console.ler("Login (3 a 20 caracteres, minúsculas/números/./_): ");
            String nome = console.ler("Nome completo: ");
            String senha = console.lerSenha("Senha (mínimo 6 caracteres): ");
            String confirmacao = console.lerSenha("Confirme a senha: ");
            if (!senha.equals(confirmacao)) {
                throw new DadosInvalidosException("A confirmação não confere com a senha.");
            }
            usuarioService.cadastrar(login, nome, senha, perfil);
            console.sucesso("Usuário cadastrado com sucesso (" + perfil + ").");
        } catch (LojaException e) {
            console.erro(e.getMessage());
        }
    }
}
