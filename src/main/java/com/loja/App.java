package com.loja;

import com.loja.controller.MainController;
import com.loja.exception.LojaException;
import com.loja.model.Perfil;
import com.loja.repository.Repositorio;
import com.loja.service.CompraService;
import com.loja.service.ProdutoService;
import com.loja.service.UsuarioService;
import com.loja.view.Console;

import java.io.File;

public class App {
    public static void main(String[] args) {
        Console console = new Console();
        try {
            Repositorio repositorio = new Repositorio(new File("dados"));
            boolean primeiraExecucao = repositorio.inicializar();

            ProdutoService produtoService = new ProdutoService(repositorio);
            produtoService.carregar();
            CompraService compraService = new CompraService(repositorio, produtoService);
            compraService.carregar();
            UsuarioService usuarioService = new UsuarioService(repositorio);
            usuarioService.carregar();

            if (primeiraExecucao) {
                produtoService.cadastrar(1, "Mouse sem fio", 5990, 25);
                produtoService.cadastrar(2, "Teclado mecânico", 24900, 10);
                produtoService.cadastrar(3, "Monitor 24\"", 89999, 5);
                produtoService.cadastrar(4, "Headset gamer", 18950, 12);
                produtoService.cadastrar(5, "Webcam Full HD", 12990, 8);
            }
            if (usuarioService.semUsuarios()) {
                usuarioService.cadastrar("admin", "Administrador", "admin123", Perfil.ADMINISTRADOR);
                console.aviso("Primeiro acesso: criado o administrador \"admin\" com a senha \"admin123\".");
                console.aviso("Entre e altere essa senha no menu do administrador (opção 8).");
                console.pausar();
            }
            new MainController(console, produtoService, compraService, usuarioService).executar();
        } catch (LojaException e) {
            console.erro("Falha ao iniciar: " + e.getMessage());
            console.println("O sistema será encerrado para não sobrescrever os arquivos da pasta \"dados\".");
            System.exit(1);
        } catch (Console.EntradaEncerradaException e) {
            console.println("\nEntrada encerrada. Até logo!");
        }
    }
}
