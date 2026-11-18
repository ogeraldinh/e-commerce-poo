package com.loja.view;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.util.Scanner;

public class Console {
    public static class EntradaEncerradaException extends RuntimeException {
        public EntradaEncerradaException() {
            super("Entrada encerrada.");
        }
    }

    private final Scanner scanner = new Scanner(System.in, "UTF-8");

    public Console() {
        try {
            System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, "UTF-8"));
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    public void println(String texto) {
        System.out.println(texto);
    }

    public void println() {
        System.out.println();
    }

    public void tela(String texto) {
        limparTela();
        String linha = "=".repeat(Math.max(40, texto.length() + 6));
        System.out.println(linha);
        System.out.println("   " + texto);
        System.out.println(linha);
    }

    public void limparTela() {
        System.out.flush();
        if (System.console() != null) {
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                try {
                    new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
                    return;
                } catch (Exception e) {
                }
            } else {
                System.out.print("\033[H\033[2J\033[3J");
                System.out.flush();
                return;
            }
        }
        System.out.print("\n".repeat(50));
    }

    public void sucesso(String texto) {
        System.out.println("[OK] " + texto);
    }

    public void erro(String texto) {
        System.out.println("[ERRO] " + texto);
    }

    public void aviso(String texto) {
        System.out.println("[!] " + texto);
    }

    public String ler(String prompt) {
        return lerLinha(prompt).replace('\t', ' ').trim();
    }

    public String lerSenha(String prompt) {
        java.io.Console terminal = System.console();
        if (terminal == null) {
            return lerLinha(prompt);
        }
        char[] senha = terminal.readPassword("%s", prompt);
        if (senha == null) {
            throw new EntradaEncerradaException();
        }
        return new String(senha);
    }

    public int lerOpcao(String prompt, int min, int max) {
        while (true) {
            try {
                int opcao = Integer.parseInt(ler(prompt));
                if (opcao >= min && opcao <= max) {
                    return opcao;
                }
            } catch (NumberFormatException ignorada) {
            }
            erro("Opção inválida. Digite um número de " + min + " a " + max + ".");
        }
    }

    public boolean confirmar(String pergunta) {
        while (true) {
            String r = ler(pergunta + " (s/n): ").toLowerCase();
            if (r.equals("s") || r.equals("sim")) {
                return true;
            }
            if (r.equals("n") || r.equals("nao") || r.equals("não")) {
                return false;
            }
            erro("Responda com 's' ou 'n'.");
        }
    }

    public void pausar() {
        ler("\nPressione ENTER para continuar...");
    }

    private String lerLinha(String prompt) {
        System.out.print(prompt);
        System.out.flush();
        if (!scanner.hasNextLine()) {
            throw new EntradaEncerradaException();
        }
        return scanner.nextLine();
    }
}
