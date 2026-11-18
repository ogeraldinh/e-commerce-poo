package com.loja.service;

import com.loja.ArquivosTeste;
import com.loja.exception.AutenticacaoException;
import com.loja.exception.DadosInvalidosException;
import com.loja.exception.PersistenciaException;
import com.loja.model.Perfil;
import com.loja.model.Usuario;
import com.loja.repository.Repositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsuarioServiceTest {
    @TempDir
    File pasta;

    private UsuarioService usuarios;

    @BeforeEach
    void preparar() throws Exception {
        Repositorio repositorio = new Repositorio(pasta);
        repositorio.inicializar();
        usuarios = new UsuarioService(repositorio);
    }

    @Test
    void loginEGuardadoEmMinusculasEBuscaIgnoraMaiusculas() throws Exception {
        Usuario criado = usuarios.cadastrar("ANA", "Ana Souza", "senha123", Perfil.COMPRADOR);

        assertEquals("ana", criado.getLogin());
        assertEquals("Ana Souza", usuarios.autenticar("Ana", "senha123").getNome());
    }

    @Test
    void naoPermiteLoginDuplicado() throws Exception {
        usuarios.cadastrar("ana", "Ana", "senha123", Perfil.COMPRADOR);

        assertThrows(DadosInvalidosException.class,
                () -> usuarios.cadastrar("ANA", "Outra Ana", "outra123", Perfil.COMPRADOR));
    }

    @Test
    void naoPermiteSenhaCurtaNemLoginInvalido() {
        assertThrows(DadosInvalidosException.class,
                () -> usuarios.cadastrar("ana", "Ana", "123", Perfil.COMPRADOR));
        assertThrows(DadosInvalidosException.class,
                () -> usuarios.cadastrar("a b", "Ana", "senha123", Perfil.COMPRADOR));
    }

    @Test
    void senhaErradaELoginInexistenteDaoAMesmaMensagem() throws Exception {
        usuarios.cadastrar("ana", "Ana", "senha123", Perfil.COMPRADOR);

        AutenticacaoException senhaErrada =
                assertThrows(AutenticacaoException.class, () -> usuarios.autenticar("ana", "errada"));
        AutenticacaoException loginErrado =
                assertThrows(AutenticacaoException.class, () -> usuarios.autenticar("naoexiste", "senha123"));

        assertEquals("Login ou senha inválidos.", senhaErrada.getMessage());
        assertEquals(senhaErrada.getMessage(), loginErrado.getMessage());
    }

    @Test
    void alterarSenhaFazAnovaFuncionarEAAntigaNao() throws Exception {
        usuarios.cadastrar("ana", "Ana", "senha123", Perfil.COMPRADOR);

        usuarios.alterarSenha("ana", "senha123", "novasenha");

        assertEquals("ana", usuarios.autenticar("ana", "novasenha").getLogin());
        assertThrows(AutenticacaoException.class, () -> usuarios.autenticar("ana", "senha123"));
    }

    @Test
    void alterarSenhaExigeASenhaAtualCorreta() throws Exception {
        usuarios.cadastrar("ana", "Ana", "senha123", Perfil.COMPRADOR);

        assertThrows(AutenticacaoException.class, () -> usuarios.alterarSenha("ana", "errada", "novasenha"));
    }

    @Test
    void senhaNuncaFicaGravadaEmTextoPuro() throws Exception {
        usuarios.cadastrar("ana", "Ana", "senhaSecreta1", Perfil.COMPRADOR);

        String arquivo = ArquivosTeste.ler(new File(pasta, "usuarios.txt"));

        assertFalse(arquivo.contains("senhaSecreta1"));
        assertTrue(arquivo.contains("ana"));
    }

    @Test
    void desativacaoBloqueiaLoginEPreservaCadastroEHashDaSenha() throws Exception {
        usuarios.cadastrar("admin", "Administrador", "admin123", Perfil.ADMINISTRADOR);
        Usuario ana = usuarios.cadastrar("ana", "Ana", "senha123", Perfil.COMPRADOR);

        usuarios.alterarSituacao("admin", "admin123", "ANA", false);

        assertFalse(usuarios.listar().stream().filter(u -> u.getLogin().equals("ana"))
                .findFirst().orElseThrow().isAtivo());
        assertEquals(ana.getHashSenha(), usuarios.listar().stream().filter(u -> u.getLogin().equals("ana"))
                .findFirst().orElseThrow().getHashSenha());
        AutenticacaoException erro = assertThrows(AutenticacaoException.class,
                () -> usuarios.autenticar("ana", "senha123"));
        assertEquals("Login ou senha inválidos.", erro.getMessage());
        assertThrows(DadosInvalidosException.class,
                () -> usuarios.cadastrar("ana", "Outra pessoa", "senha456", Perfil.COMPRADOR));
    }

    @Test
    void desativacaoExigeSenhaDoAdministrador() throws Exception {
        usuarios.cadastrar("admin", "Administrador", "admin123", Perfil.ADMINISTRADOR);
        usuarios.cadastrar("ana", "Ana", "senha123", Perfil.COMPRADOR);

        assertThrows(AutenticacaoException.class,
                () -> usuarios.alterarSituacao("admin", "errada", "ana", false));
        assertThrows(AutenticacaoException.class,
                () -> usuarios.alterarSituacao("admin", null, "ana", false));
        assertTrue(usuarios.autenticar("ana", "senha123").isAtivo());
        usuarios.alterarSituacao("admin", "admin123", "ana", false);
        assertFalse(usuarios.listar().stream().filter(u -> u.getLogin().equals("ana"))
                .findFirst().orElseThrow().isAtivo());
    }

    @Test
    void reativacaoPermiteEntrarComAMesmaSenha() throws Exception {
        usuarios.cadastrar("admin", "Administrador", "admin123", Perfil.ADMINISTRADOR);
        usuarios.cadastrar("ana", "Ana", "senha123", Perfil.COMPRADOR);

        usuarios.alterarSituacao("admin", "admin123", "ana", false);
        usuarios.alterarSituacao("admin", "admin123", "ana", true);

        assertTrue(usuarios.autenticar("ana", "senha123").isAtivo());
    }

    @Test
    void usuarioDesativadoPermaneceDesativadoDepoisDeReiniciar() throws Exception {
        usuarios.cadastrar("admin", "Administrador", "admin123", Perfil.ADMINISTRADOR);
        usuarios.cadastrar("ana", "Ana", "senha123", Perfil.COMPRADOR);
        usuarios.alterarSituacao("admin", "admin123", "ana", false);

        UsuarioService outraExecucao = new UsuarioService(new Repositorio(pasta));
        outraExecucao.carregar();

        assertThrows(AutenticacaoException.class, () -> outraExecucao.autenticar("ana", "senha123"));
        assertFalse(outraExecucao.listar().stream().filter(u -> u.getLogin().equals("ana"))
                .findFirst().orElseThrow().isAtivo());
        outraExecucao.alterarSituacao("admin", "admin123", "ana", true);
        assertEquals("ana", outraExecucao.autenticar("ana", "senha123").getLogin());
    }

    @Test
    void administradorNaoPodeDesativarPropriaConta() throws Exception {
        usuarios.cadastrar("admin", "Administrador", "admin123", Perfil.ADMINISTRADOR);
        usuarios.cadastrar("outro", "Outro admin", "senha123", Perfil.ADMINISTRADOR);

        assertThrows(DadosInvalidosException.class, () -> usuarios.alterarSituacao("admin", "admin123", "admin", false));
        assertTrue(usuarios.autenticar("admin", "admin123").isAtivo());
    }

    @Test
    void ultimoAdministradorAtivoNaoPodeSerDesativado() throws Exception {
        usuarios.cadastrar("admin", "Administrador", "admin123", Perfil.ADMINISTRADOR);

        assertThrows(DadosInvalidosException.class, () -> usuarios.alterarSituacao("admin", "admin123", "admin", false));
        assertTrue(usuarios.autenticar("admin", "admin123").isAtivo());
    }

    @Test
    void compradorEAdministradorInativoNaoPodemGerenciarUsuarios() throws Exception {
        usuarios.cadastrar("admin", "Administrador", "admin123", Perfil.ADMINISTRADOR);
        usuarios.cadastrar("outro", "Outro", "senha123", Perfil.ADMINISTRADOR);
        usuarios.cadastrar("ana", "Ana", "senha123", Perfil.COMPRADOR);

        assertThrows(DadosInvalidosException.class, () -> usuarios.alterarSituacao("ana", "senha123", "outro", false));
        usuarios.alterarSituacao("admin", "admin123", "outro", false);
        assertThrows(DadosInvalidosException.class, () -> usuarios.alterarSituacao("outro", "senha123", "ana", false));
    }

    @Test
    void naoPermiteDesativarOuReativarRepetidamente() throws Exception {
        usuarios.cadastrar("admin", "Administrador", "admin123", Perfil.ADMINISTRADOR);
        usuarios.cadastrar("ana", "Ana", "senha123", Perfil.COMPRADOR);

        assertThrows(DadosInvalidosException.class, () -> usuarios.alterarSituacao("admin", "admin123", "ana", true));
        usuarios.alterarSituacao("admin", "admin123", "ana", false);
        assertThrows(DadosInvalidosException.class, () -> usuarios.alterarSituacao("admin", "admin123", "ana", false));
    }

    @Test
    void falhaAoGravarSituacaoNaoAlteraUsuarioEmMemoria() throws Exception {
        usuarios.cadastrar("admin", "Administrador", "admin123", Perfil.ADMINISTRADOR);
        usuarios.cadastrar("ana", "Ana", "senha123", Perfil.COMPRADOR);
        Repositorio comFalha = new Repositorio(pasta) {
            @Override
            public void salvarUsuarios(List<Usuario> lista) throws PersistenciaException {
                throw new PersistenciaException("disco cheio");
            }
        };
        UsuarioService outraExecucao = new UsuarioService(comFalha);
        outraExecucao.carregar();

        assertThrows(PersistenciaException.class, () -> outraExecucao.alterarSituacao("admin", "admin123", "ana", false));
        assertTrue(outraExecucao.autenticar("ana", "senha123").isAtivo());
    }

    @Test
    void usuarioContinuaPodendoEntrarDepoisDeReiniciar() throws Exception {
        usuarios.cadastrar("ana", "Ana", "senha123", Perfil.ADMINISTRADOR);

        UsuarioService outraExecucao = new UsuarioService(new Repositorio(pasta));
        outraExecucao.carregar();

        assertEquals(Perfil.ADMINISTRADOR, outraExecucao.autenticar("ana", "senha123").getPerfil());
    }
}
