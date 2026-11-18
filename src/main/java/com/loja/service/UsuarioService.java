package com.loja.service;

import com.loja.exception.AutenticacaoException;
import com.loja.exception.DadosInvalidosException;
import com.loja.exception.LojaException;
import com.loja.exception.PersistenciaException;
import com.loja.model.Perfil;
import com.loja.model.Usuario;
import com.loja.repository.Repositorio;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class UsuarioService {
    private static final int TAMANHO_MINIMO_SENHA = 6;

    private final Repositorio repositorio;
    private List<Usuario> usuarios = new ArrayList<>();

    public UsuarioService(Repositorio repositorio) {
        this.repositorio = repositorio;
    }

    public void carregar() throws PersistenciaException {
        this.usuarios = repositorio.carregarUsuarios();
    }

    public boolean semUsuarios() {
        return usuarios.isEmpty();
    }

    public List<Usuario> listar() {
        return new ArrayList<>(usuarios);
    }

    public Usuario cadastrar(String login, String nome, String senha, Perfil perfil) throws LojaException {
        String loginNormalizado = normalizar(login);
        validarSenha(senha);
        if (buscar(loginNormalizado) != null) {
            throw new DadosInvalidosException("Já existe um usuário com o login \"" + loginNormalizado + "\".");
        }
        String salt = novoSalt();
        Usuario novo = new Usuario(loginNormalizado, nome, perfil, salt, hash(senha, salt));
        List<Usuario> copia = new ArrayList<>(usuarios);
        int posicao = 0;
        while (posicao < copia.size() && copia.get(posicao).getLogin().compareTo(loginNormalizado) < 0) {
            posicao++;
        }
        copia.add(posicao, novo);
        persistir(copia);
        return novo;
    }

    public Usuario autenticar(String login, String senha) throws AutenticacaoException {
        Usuario u = buscar(normalizar(login));
        if (u == null || !u.isAtivo() || !senhaConfere(u, senha)) {
            throw new AutenticacaoException("Login ou senha inválidos.");
        }
        return u;
    }

    public void alterarSenha(String login, String senhaAtual, String novaSenha) throws LojaException {
        Usuario u = buscar(normalizar(login));
        if (u == null || !senhaConfere(u, senhaAtual)) {
            throw new AutenticacaoException("Senha atual incorreta.");
        }
        validarSenha(novaSenha);
        String salt = novoSalt();
        Usuario atualizado = new Usuario(u.getLogin(), u.getNome(), u.getPerfil(), salt, hash(novaSenha, salt),
                u.isAtivo());
        List<Usuario> copia = new ArrayList<>(usuarios);
        copia.set(copia.indexOf(u), atualizado);
        persistir(copia);
    }

    public void alterarSituacao(String loginAdministrador, String senhaAdministrador, String loginAlvo, boolean ativo) throws LojaException {
        Usuario administrador = buscar(normalizar(loginAdministrador));
        if (administrador == null || !administrador.isAtivo()
                || administrador.getPerfil() != Perfil.ADMINISTRADOR) {
            throw new DadosInvalidosException("Somente um administrador ativo pode gerenciar usuários.");
        }
        if (!ativo && !senhaConfere(administrador, senhaAdministrador)) {
            throw new AutenticacaoException("Senha de administrador incorreta.");
        }

        Usuario usuario = buscar(normalizar(loginAlvo));
        if (usuario == null) {
            throw new DadosInvalidosException("Usuário não encontrado.");
        }
        if (usuario.isAtivo() == ativo) {
            throw new DadosInvalidosException(ativo ? "Usuário já está ativo." : "Usuário já está inativo.");
        }
        if (!ativo && usuario.getPerfil() == Perfil.ADMINISTRADOR) {
            if (usuario.getLogin().equals(administrador.getLogin())) {
                throw new DadosInvalidosException("Você não pode desativar sua própria conta.");
            }
            long administradoresAtivos = usuarios.stream()
                    .filter(u -> u.getPerfil() == Perfil.ADMINISTRADOR && u.isAtivo()).count();
            if (administradoresAtivos <= 1) {
                throw new DadosInvalidosException("Não é possível desativar o último administrador ativo.");
            }
        }

        Usuario atualizado = new Usuario(usuario.getLogin(), usuario.getNome(), usuario.getPerfil(),
                usuario.getSalt(), usuario.getHashSenha(), ativo);
        List<Usuario> copia = new ArrayList<>(usuarios);
        copia.set(copia.indexOf(usuario), atualizado);
        persistir(copia);
    }

    private Usuario buscar(String login) {
        for (Usuario u : usuarios) {
            if (u.getLogin().equals(login)) {
                return u;
            }
        }
        return null;
    }

    private static boolean senhaConfere(Usuario u, String senha) {
        return u.getHashSenha().equals(hash(senha == null ? "" : senha, u.getSalt()));
    }

    private static String normalizar(String login) {
        return login == null ? "" : login.trim().toLowerCase();
    }

    private static void validarSenha(String senha) throws DadosInvalidosException {
        if (senha == null || senha.length() < TAMANHO_MINIMO_SENHA) {
            throw new DadosInvalidosException("A senha deve ter pelo menos " + TAMANHO_MINIMO_SENHA + " caracteres.");
        }
    }

    private static String novoSalt() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    private static String hash(String senha, String salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), Base64.getDecoder().decode(salt), 120_000, 256);
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Algoritmo de hash indisponível.", e);
        }
    }

    private void persistir(List<Usuario> novoEstado) throws PersistenciaException {
        repositorio.salvarUsuarios(novoEstado);
        this.usuarios = novoEstado;
    }
}
