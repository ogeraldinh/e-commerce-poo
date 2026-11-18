# Loja Virtual – Java (terminal, MVC)

Sistema de compras de uma loja virtual operado por menus no terminal, com login, carrinho, três formas de pagamento e persistência em arquivos de texto.

## Executar com Maven (JDK 17+)

Abra um terminal **na pasta `e-commerce-poo`**, onde está o `pom.xml`.

| Comando | O que faz |
| --- | --- |
| `mvn compile exec:java` | Compila e executa a loja. |
| `mvn exec:java` | Executa usando classes já compiladas. |
| `mvn clean package` | Apaga a compilação anterior, recompila e gera o JAR. |
| `java -jar target/loja-virtual-terminal-1.0.jar` | Executa o JAR gerado pelo comando anterior. |

A pasta `dados/` é lida a partir da pasta em que o comando é executado. Execute sempre a partir da raiz do projeto para manter o mesmo estoque e histórico.

- Primeiro acesso: administrador `admin` / senha `admin123` (altere a senha no menu).

- No Windows, para melhorar a exibição de acentos, utilize `chcp 65001` antes de iniciar se necessário.

## Estrutura (MVC)

```
com.loja
├── App                      inicialização
├── model/                   Produto, Item, Carrinho, Compra, Usuario, Perfil
├── pagamento/               FormaPagamento (abstrata), Cartao, CartaoCredito, CartaoDebito, Pix
├── view/                    Console (entrada/saída), LojaView (exibição)
├── controller/              MainController (login), ContaController, AdminController, CompradorController
├── service/                 ProdutoService, CompraService, UsuarioService (regras de negócio)
├── repository/              Repositorio (único lugar que lê/escreve arquivos)
├── exception/               exceções do domínio
└── util/Formatador          dinheiro, preços, resumo da compra
```

## Funcionalidades

* **Login:** perfis Administrador e Comprador, criação de conta de comprador, 3 tentativas, troca de senha.
  Senhas gravadas só como salt + hash PBKDF2-SHA256.
* **Administrador:** listar, consultar, cadastrar, editar e remover produtos; ver vendas; gerenciar usuários (listar, cadastrar, desativar e reativar contas).
  A desativação exige que o administrador confirme sua própria senha e é lógica: bloqueia o login, preserva o histórico de compras e reserva o login. O administrador não pode desativar a própria conta nem o último administrador ativo.
* **Comprador:** ver produtos, carrinho (adicionar, remover, alterar quantidade, subtotal), finalizar compra, histórico com total gasto.
* **Pagamento (polimorfismo):** crédito (sem desconto), débito (−10%), Pix (−5%). `CompradorController` escolhe a classe de pagamento no menu; `CompraService` usa somente `FormaPagamento`, sem `if/switch` por tipo.
* **Tela limpa:** cada menu/ação é uma nova tela (`Console.tela`); resultados ficam visíveis até o ENTER.
* **Preço histórico:** cada item da compra guarda nome e preço da época; editar o produto não altera compras antigas.

## Consistência dos arquivos (justificativa)

Concluir uma compra altera dois arquivos (`compras.txt` e `produtos.txt`). Para nunca ficar com compra sem baixa de estoque (ou o contrário),
`Repositorio.registrarCompra` grava em duas fases:

1. **Preparar:** grava os novos conteúdos em `*.tmp` e uma cópia dos atuais em `*.bak`. O estado real não é tocado.
2. Cria o marcador `transacao.pendente`.
3. **Efetivar:** substitui os arquivos reais pelos `.tmp` (`File.renameTo`).
4. **Commit:** apaga o marcador e os `.bak`.

Erro na fase 3 → os `.bak` são restaurados na hora. Queda do programa → na próxima execução, se o marcador existir, `inicializar()` restaura os `.bak`
(a compra incompleta é descartada junto com a baixa de estoque).

No serviço, o estoque é revalidado no checkout, os cálculos usam cópias, e a memória só é atualizada depois que a gravação deu certo.
Detalhes do `java.io`: `getFD().sync()` força a escrita em disco; no Windows `renameTo` falha se o destino existe, então o código apaga o destino e
tenta de novo, e `inicializar()` recupera o `.tmp` caso a queda ocorra nesse intervalo.

## Exceções

Todas herdam de `LojaException` e são tratadas nos controllers sem encerrar o programa: `DadosInvalidosException`, `QuantidadeInvalidaException`,
`EstoqueInsuficienteException`, `ProdutoNaoEncontradoException`, `CarrinhoVazioException`, `PagamentoRecusadoException` (permite corrigir e tentar de novo),
`AutenticacaoException` e `PersistenciaException` (arquivo corrompido: avisa e encerra para não sobrescrever os dados).

## Testes (JUnit 5)

```bash
mvn test
```
São 93 testes, todos em `src/test/java`, com a mesma estrutura de pacotes do código. Usam só `@Test`, `@BeforeEach`, `@TempDir` e os `assert*` do JUnit.

| Classe de teste | O que garante |
|---|---|
| `service/CompraServiceTest` | **o principal**: descontos, baixa de estoque, histórico; pagamento recusado ou falha ao gravar não alteram nada; estoque conferido de novo ao finalizar; preço do histórico não muda |
| `repository/RepositorioTest` | gravar e reler os três arquivos; compra com vários itens; **recuperação após queda**; arquivo corrompido |
| `pagamento/PagamentoTest` | crédito 0%, débito 10%, Pix 5% e arredondamento; validação de cartão e de chave Pix |
| `model/CarrinhoTest` | somar itens, limite de estoque, quantidade inválida, alterar e remover |
| `model/ProdutoTest` | validações do produto (preço, estoque, nome, id) |
| `util/FormatadorTest` | leitura de preços (`12,50`, `1.234,56`), formatação de dinheiro, quantidades |
| `service/ProdutoServiceTest` | ordem por id, id duplicado, editar, remover; lista em memória não muda se a gravação falhar |
| `service/UsuarioServiceTest` | login em minúsculas, senhas, mesma mensagem de erro, senha nunca em texto puro, desativação/reativação, proteção de administradores |

Duas técnicas aparecem em vários testes:

* **`@TempDir`**: cada teste ganha uma pasta temporária que o JUnit apaga depois, então os testes nunca mexem na pasta `dados/` real.
* **Simular falha de disco**: cria-se uma subclasse anônima de `Repositorio` cujo método de gravar lança `PersistenciaException`. Assim se prova que o estoque e o histórico continuam intactos.

Os nomes dos métodos descrevem o comportamento esperado (ex.: `falhaAoGravarNaoAlteraEstoqueNemHistorico`), então a lista de testes serve como especificação do sistema.
Os testes de cartão usam validades `01/20` (vencida) e `12/99` (válida), para não dependerem da data em que rodam.

## Arquivos (`dados/`, texto separado por tabulação)

```
produtos.txt : id  nome  preco  quantidade
usuarios.txt : login  nome  perfil  salt  hashSenha  ativo (true/false)
compras.txt  : C  id  dataHora  comprador  pagamento  subtotal  desconto  valorFinal      (uma linha por compra)
               I  idProduto  nome  quantidade  precoUnitario                              (uma linha por item, logo abaixo da compra)
```
Valores em **centavos** (`5990` = R$ 59,90), o que evita `BigDecimal` e erros de arredondamento.

Arquivos de usuários antigos com cinco campos continuam sendo aceitos; ao carregar, esses usuários são considerados ativos.
