package com.loja.repository;

import com.loja.exception.DadosInvalidosException;
import com.loja.exception.PersistenciaException;
import com.loja.model.Compra;
import com.loja.model.Item;
import com.loja.model.Perfil;
import com.loja.model.Produto;
import com.loja.model.Usuario;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Repositorio {
    private final File diretorio;
    private final File produtosArq;
    private final File comprasArq;
    private final File usuariosArq;
    private final File produtosTmp;
    private final File comprasTmp;
    private final File usuariosTmp;
    private final File produtosBak;
    private final File comprasBak;
    private final File marcador;

    public Repositorio(File diretorio) {
        this.diretorio = diretorio;
        this.produtosArq = new File(diretorio, "produtos.txt");
        this.comprasArq = new File(diretorio, "compras.txt");
        this.usuariosArq = new File(diretorio, "usuarios.txt");
        this.produtosTmp = new File(diretorio, "produtos.txt.tmp");
        this.comprasTmp = new File(diretorio, "compras.txt.tmp");
        this.usuariosTmp = new File(diretorio, "usuarios.txt.tmp");
        this.produtosBak = new File(diretorio, "produtos.txt.bak");
        this.comprasBak = new File(diretorio, "compras.txt.bak");
        this.marcador = new File(diretorio, "transacao.pendente");
    }

    public boolean inicializar() throws PersistenciaException {
        try {
            if (!diretorio.isDirectory() && !diretorio.mkdirs()) {
                throw new IOException("não foi possível criar a pasta");
            }
            if (marcador.exists()) {
                restaurar(produtosBak, produtosArq, produtosTmp);
                restaurar(comprasBak, comprasArq, comprasTmp);
                apagar(marcador);
            }
            recuperarSeAusente(produtosArq, produtosTmp);
            recuperarSeAusente(comprasArq, comprasTmp);
            recuperarSeAusente(usuariosArq, usuariosTmp);
            limparTemporarios();
            apagar(usuariosTmp);

            boolean primeiraExecucao = !produtosArq.exists() && !comprasArq.exists();
            criarSeAusente(produtosArq);
            criarSeAusente(comprasArq);
            criarSeAusente(usuariosArq);
            return primeiraExecucao;
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível preparar a pasta de dados ("
                    + diretorio.getAbsolutePath() + "): " + e.getMessage(), e);
        }
    }

    public List<Produto> carregarProdutos() throws PersistenciaException {
        List<String> linhas = lerLinhas(produtosArq);
        List<Produto> produtos = new ArrayList<>();
        for (int i = 0; i < linhas.size(); i++) {
            try {
                String[] c = campos(linhas.get(i), 4);
                Produto p = new Produto(Integer.parseInt(c[0]), c[1], Long.parseLong(c[2]), Integer.parseInt(c[3]));
                for (Produto existente : produtos) {
                    if (existente.getId() == p.getId()) {
                        throw new IllegalArgumentException("identificador duplicado " + p.getId());
                    }
                }
                produtos.add(p);
            } catch (IllegalArgumentException | DadosInvalidosException e) {
                throw corrompido("produtos.txt", i, e);
            }
        }
        return produtos;
    }

    public List<Usuario> carregarUsuarios() throws PersistenciaException {
        List<String> linhas = lerLinhas(usuariosArq);
        List<Usuario> usuarios = new ArrayList<>();
        for (int i = 0; i < linhas.size(); i++) {
            try {
                String[] c = linhas.get(i).split("\t", -1);
                if (c.length != 5 && c.length != 6) {
                    throw new IllegalArgumentException("esperado 5 ou 6 campos, encontrado " + c.length);
                }
                if (c.length == 6 && !c[5].equals("true") && !c[5].equals("false")) {
                    throw new IllegalArgumentException("estado do usuário inválido");
                }
                // Cadastros antigos têm 5 campos e são considerados ativos.
                boolean ativo = c.length == 5 || Boolean.parseBoolean(c[5]);
                Usuario u = new Usuario(c[0], c[1], Perfil.valueOf(c[2]), c[3], c[4], ativo);
                for (Usuario existente : usuarios) {
                    if (existente.getLogin().equals(u.getLogin())) {
                        throw new IllegalArgumentException("login duplicado " + u.getLogin());
                    }
                }
                usuarios.add(u);
            } catch (IllegalArgumentException | DadosInvalidosException e) {
                throw corrompido("usuarios.txt", i, e);
            }
        }
        return usuarios;
    }

    public List<Compra> carregarCompras() throws PersistenciaException {
        List<String> linhas = lerLinhas(comprasArq);
        List<Compra> compras = new ArrayList<>();
        String[] cabecalho = null;
        List<Item> itens = null;
        for (int i = 0; i < linhas.size(); i++) {
            try {
                String[] c = linhas.get(i).split("\t", -1);
                if (c[0].equals("C")) {
                    campos(linhas.get(i), 8);
                    if (cabecalho != null) {
                        compras.add(montarCompra(cabecalho, itens));
                    }
                    cabecalho = c;
                    itens = new ArrayList<>();
                } else if (c[0].equals("I") && cabecalho != null) {
                    campos(linhas.get(i), 5);
                    itens.add(new Item(Integer.parseInt(c[1]), c[2], Integer.parseInt(c[3]), Long.parseLong(c[4])));
                } else {
                    throw new IllegalArgumentException("linha desconhecida");
                }
            } catch (IllegalArgumentException e) {
                throw corrompido("compras.txt", i, e);
            }
        }
        if (cabecalho != null) {
            compras.add(montarCompra(cabecalho, itens));
        }
        return compras;
    }

    public void salvarProdutos(List<Produto> produtos) throws PersistenciaException {
        salvar(produtosArq, produtosTmp, linhasDosProdutos(produtos), "os produtos");
    }

    public void salvarUsuarios(List<Usuario> usuarios) throws PersistenciaException {
        List<String> linhas = new ArrayList<>();
        for (Usuario u : usuarios) {
            linhas.add(String.join("\t", u.getLogin(), u.getNome(), u.getPerfil().name(), u.getSalt(),
                    u.getHashSenha(), String.valueOf(u.isAtivo())));
        }
        salvar(usuariosArq, usuariosTmp, linhas, "os usuários");
    }

    private static void salvar(File arquivo, File tmp, List<String> linhas, String descricao)
            throws PersistenciaException {
        try {
            escrever(tmp, linhas);
            mover(tmp, arquivo);
        } catch (IOException e) {
            tentarApagar(tmp);
            throw new PersistenciaException("Não foi possível gravar " + descricao + ": " + e.getMessage(), e);
        }
    }

    public void registrarCompra(Compra compra, List<Produto> produtosAtualizados) throws PersistenciaException {
        boolean efetivando = false;
        try {
            List<String> linhasCompras = ler(comprasArq);
            escrever(comprasBak, linhasCompras);
            escrever(produtosBak, ler(produtosArq));

            linhasCompras.add(String.join("\t", "C", String.valueOf(compra.getId()), compra.getDataHora(),
                    compra.getComprador(), compra.getFormaPagamento(), String.valueOf(compra.getSubtotal()),
                    String.valueOf(compra.getDesconto()), String.valueOf(compra.getValorFinal())));
            for (Item i : compra.getItens()) {
                linhasCompras.add(String.join("\t", "I", String.valueOf(i.getProdutoId()), i.getNome(),
                        String.valueOf(i.getQuantidade()), String.valueOf(i.getPrecoUnitario())));
            }
            escrever(comprasTmp, linhasCompras);
            escrever(produtosTmp, linhasDosProdutos(produtosAtualizados));

            escrever(marcador, List.of("pendente"));
            efetivando = true;
            mover(comprasTmp, comprasArq);
            mover(produtosTmp, produtosArq);
            apagar(marcador);
            efetivando = false;
        } catch (IOException e) {
            String complemento = "";
            if (efetivando) {
                try {
                    restaurar(produtosBak, produtosArq, produtosTmp);
                    restaurar(comprasBak, comprasArq, comprasTmp);
                    apagar(marcador);
                } catch (IOException falhaRollback) {
                    complemento = " O sistema tentará restaurar os dados automaticamente na próxima execução.";
                }
            }
            throw new PersistenciaException("Não foi possível registrar a compra; nenhuma alteração foi "
                    + "aplicada. Detalhe: " + e.getMessage() + "." + complemento, e);
        } finally {
            try {
                limparTemporarios();
            } catch (IOException ignorada) {
            }
        }
    }

    private static Compra montarCompra(String[] c, List<Item> itens) {
        return new Compra(Integer.parseInt(c[1]), c[2], c[3], itens, c[4],
                Long.parseLong(c[5]), Long.parseLong(c[6]), Long.parseLong(c[7]));
    }

    private static List<String> linhasDosProdutos(List<Produto> produtos) {
        List<String> linhas = new ArrayList<>();
        for (Produto p : produtos) {
            linhas.add(String.join("\t", String.valueOf(p.getId()), p.getNome(), String.valueOf(p.getPreco()),
                    String.valueOf(p.getQuantidade())));
        }
        return linhas;
    }

    private static String[] campos(String linha, int esperado) {
        String[] c = linha.split("\t", -1);
        if (c.length != esperado) {
            throw new IllegalArgumentException("esperado " + esperado + " campos, encontrado " + c.length);
        }
        return c;
    }

    private static PersistenciaException corrompido(String arquivo, int indice, Exception causa) {
        return new PersistenciaException("Arquivo " + arquivo + " corrompido na linha " + (indice + 1)
                + ": " + causa.getMessage(), causa);
    }

    private List<String> lerLinhas(File arquivo) throws PersistenciaException {
        try {
            return ler(arquivo);
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível ler o arquivo " + arquivo.getName()
                    + ": " + e.getMessage(), e);
        }
    }

    private static List<String> ler(File arquivo) throws IOException {
        List<String> linhas = new ArrayList<>();
        if (!arquivo.exists()) {
            return linhas;
        }
        try (Scanner leitor = new Scanner(arquivo, "UTF-8")) {
            while (leitor.hasNextLine()) {
                String linha = leitor.nextLine();
                if (!linha.isBlank()) {
                    linhas.add(linha);
                }
            }
        }
        return linhas;
    }

    private static void escrever(File destino, List<String> linhas) throws IOException {
        FileOutputStream saida = new FileOutputStream(destino);
        try (BufferedWriter escritor = new BufferedWriter(new OutputStreamWriter(saida, "UTF-8"))) {
            for (String linha : linhas) {
                escritor.write(linha);
                escritor.newLine();
            }
            escritor.flush();
            saida.getFD().sync();
        }
    }

    private static void apagar(File arquivo) throws IOException {
        if (arquivo.exists() && !arquivo.delete()) {
            throw new IOException("não foi possível apagar " + arquivo.getName());
        }
    }

    private static void tentarApagar(File arquivo) {
        try {
            apagar(arquivo);
        } catch (IOException ignorada) {
        }
    }

    private static void criarSeAusente(File arquivo) throws IOException {
        if (!arquivo.exists() && !arquivo.createNewFile()) {
            throw new IOException("não foi possível criar " + arquivo.getName());
        }
    }

    private static void mover(File origem, File destino) throws IOException {
        if (origem.renameTo(destino)) {
            return;
        }
        apagar(destino);
        if (!origem.renameTo(destino)) {
            throw new IOException("não foi possível substituir " + destino.getName());
        }
    }

    private static void recuperarSeAusente(File real, File tmp) throws IOException {
        if (!real.exists() && tmp.exists()) {
            mover(tmp, real);
        }
    }

    private static void restaurar(File backup, File real, File tmp) throws IOException {
        if (backup.exists()) {
            escrever(tmp, ler(backup));
            mover(tmp, real);
        }
    }

    private void limparTemporarios() throws IOException {
        apagar(produtosTmp);
        apagar(comprasTmp);
        if (!marcador.exists()) {
            apagar(produtosBak);
            apagar(comprasBak);
        }
    }
}
