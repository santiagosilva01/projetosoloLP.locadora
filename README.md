# Locadora de mídias em Java

Projeto didático em Java que simula uma pequena locadora. Dois clientes podem comprar jogos e músicas, alugar um filme/série, devolver itens alugados, solicitar reembolso e consultar suas listas de compras e aluguéis.

O programa usa janelas do `JOptionPane` para interação. Ele foi construído para praticar conceitos importantes de Programação Orientada a Objetos (POO): classes abstratas, herança, interfaces, polimorfismo, coleções, exceções e organização por pacotes.

## Objetivos de aprendizagem

Ao estudar este projeto, é possível observar:

- como uma classe abstrata reúne dados comuns;
- como classes filhas especializam esse comportamento;
- quando usar `extends` e quando usar `implements`;
- como uma interface evita o uso de `instanceof`;
- como guardar objetos em `ArrayList`;
- como tratar uma situação excepcional com `try`/`catch`;
- como montar um menu gráfico simples com `JOptionPane`;
- como separar parcialmente interface, regras de negócio e entidades do domínio.

## Requisitos e execução

Use JDK 17 ou mais recente. O projeto utiliza a sintaxe moderna de `switch` com `->`.

No PowerShell, na raiz do projeto, execute:

```powershell
$fontes = Get-ChildItem src -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
javac -encoding UTF-8 -d out $fontes
java -cp out Negociar.Aluguel
```

O que cada comando faz:

| Comando | Explicação |
| --- | --- |
| `Get-ChildItem ...` | Obtém todos os arquivos `.java` dentro de `src`. |
| `javac -d out ...` | Compila os arquivos e coloca os `.class` na pasta `out`. |
| `java -cp out Negociar.Aluguel` | Executa a classe `Aluguel`, onde está o método `main`. |

Também é possível executar `Aluguel.java` diretamente pela IDE, usando o botão de executar ao lado do método `main`.

## Estrutura de pastas

```text
src/
|-- Negociar/
|   |-- Aluguel.java
|   `-- Cliente.java
`
`-- Produtos/
    |-- Alugavel.java
    |-- Compravel.java
    |-- FilmeESerie.java
    |-- Jogo.java
    |-- Midia.java
    |-- MidiaJaAlugadaException.java
    `-- Musica.java
```

Os pacotes têm responsabilidades diferentes:

| Pacote | Responsabilidade |
| --- | --- |
| `Produtos` | Modela os tipos de mídia e suas regras específicas. |
| `Negociar` | Representa os clientes e controla o menu da aplicação. |

## Visão geral do modelo

```text
                         Midia (abstrata)
                _____________|______________
               |             |              |
       FilmeESerie          Jogo          Musica
           |                 |              |
      Alugavel           Compravel      Compravel

Cliente --- mantém listas de ---> Alugavel e Compravel
Aluguel --- cria objetos e apresenta o menu JOptionPane
```

Existem dois tipos de operação no domínio:

- **Aluguel:** uma mídia pode ser alugada e devolvida.
- **Compra:** uma mídia pode ser comprada e depois reembolsada.

No código atual, `FilmeESerie` é alugável. `Jogo` e `Musica` são compráveis.

---

# Parte 1 — Pacote `Produtos`

## `Midia.java`: a classe abstrata

`Midia` representa aquilo que é comum a qualquer mídia do sistema. Ela é abstrata porque não faz sentido criar uma mídia genérica: o programa trabalha com tipos concretos, como jogo, música ou filme.

```java
public abstract class Midia {
    private int id;
    private String nome;
    private Double valorBase;
    private boolean alugado;

    public abstract String getDescricao();
}
```

### Atributos

| Atributo | Significado |
| --- | --- |
| `id` | Identificador numérico da mídia. |
| `nome` | Nome exibido ao usuário. |
| `valorBase` | Preço usado na compra ou no aluguel. |
| `alugado` | Estado de disponibilidade para aluguel. |

Os atributos são `private`. Esse é o princípio de **encapsulamento**: outras classes não alteram os campos diretamente; usam métodos como `getNome()`, `getValorBase()` e `setAlugado(...)`.

### Método abstrato

```java
public abstract String getDescricao();
```

Uma mídia precisa ter uma descrição, mas a classe `Midia` não sabe qual é a informação específica de cada tipo. Portanto, ela obriga suas subclasses a implementarem esse método.

- Um filme retorna o diretor.
- Um jogo retorna a empresa.
- Uma música retorna o autor.

Essa obrigação é uma forma simples de polimorfismo: o código pode chamar `getDescricao()` sem precisar saber qual é o tipo concreto da mídia.

## `Alugavel.java`: contrato para aluguel

Uma interface é um contrato. Ao escrever `implements Alugavel`, a classe afirma que possui os métodos definidos pela interface.

```java
public interface Alugavel {
    String getNome();
    String getDescricao();
    Double getValorBase();

    void alugar();
    void devolver();
}
```

`alugar()` e `devolver()` representam as operações de aluguel. Os getters também fazem parte do contrato porque a classe `Cliente` precisa mostrar nome, descrição e valor mesmo quando trabalha apenas com uma referência do tipo `Alugavel`.

## `Compravel.java`: contrato para compra

```java
public interface Compravel {
    String getNome();
    String getDescricao();
    Double getValorBase();

    void comprar();
    void reembolso();
    boolean isVendido();
}
```

| Método | Papel no sistema |
| --- | --- |
| `comprar()` | Marca a mídia como vendida. |
| `reembolso()` | Cancela a venda e libera a mídia novamente. |
| `isVendido()` | Informa se a mídia já foi comprada. |

Uma interface descreve a capacidade do objeto, e não sua origem. Por isso, tanto `Jogo` quanto `Musica` conseguem implementar `Compravel`.

## `FilmeESerie.java`: mídia alugável

```java
public class FilmeESerie extends Midia implements Alugavel
```

Essa linha mostra duas relações diferentes:

- `extends Midia`: filme/série **é uma** mídia e herda seus atributos e métodos.
- `implements Alugavel`: filme/série **pode ser alugado** e deve implementar os métodos do contrato.

O atributo específico da classe é `diretor`. Assim, `getDescricao()` retorna uma frase baseada nesse campo.

### Regra de aluguel

```java
public void alugar() {
    if (isAlugado()) {
        throw new MidiaJaAlugadaException(getNome() + " já está alugada.");
    }
    setAlugado(true);
}
```

Antes de mudar o estado da mídia, o método verifica se ela já está alugada. Se estiver, interrompe a operação com uma exceção. Caso contrário, altera `alugado` para `true`.

O método `devolver()` faz o caminho inverso:

```java
public void devolver() {
    setAlugado(false);
}
```

## `Jogo.java`: mídia comprável

```java
public class Jogo extends Midia implements Compravel
```

Além dos dados herdados de `Midia`, um jogo possui:

| Campo | Função |
| --- | --- |
| `empresa` | Empresa associada ao jogo. |
| `vendido` | Controla se a compra já ocorreu. |

Os métodos principais apenas atualizam esse estado:

```java
public void comprar()   { this.vendido = true; }
public void reembolso() { this.vendido = false; }
```

`isVendido()` consulta o estado atual e `getDescricao()` informa a empresa.

## `Musica.java`: outra mídia comprável

`Musica` possui a mesma capacidade de compra de `Jogo`, mas adiciona o campo `autor` em vez de `empresa`.

```java
public class Musica extends Midia implements Compravel
```

Esse é um bom exemplo de reutilização: as duas classes têm a mesma regra de compra, mas têm descrições específicas. No projeto atual a lógica foi repetida nas duas classes; em uma versão maior, ela poderia ser extraída para outra abstração caso a repetição cresça.

## `MidiaJaAlugadaException.java`: exceção de domínio

```java
public class MidiaJaAlugadaException extends RuntimeException
```

Essa classe representa um erro que faz sentido para o domínio da locadora: tentar alugar algo que já está alugado.

Ela herda de `RuntimeException`, portanto não é obrigatório declará-la na assinatura do método com `throws`. Mesmo assim, `Cliente` decide tratá-la para mostrar uma mensagem clara ao usuário.

---

# Parte 2 — Pacote `Negociar`

## `Cliente.java`: regras relacionadas a cada cliente

`Cliente` representa quem realiza as operações de compra, aluguel, devolução e reembolso.

```java
public class Cliente {
    private Double dinheiro;
    private int id;
    private String nome;
    private List<Alugavel> colecao;
    private List<Compravel> compras;
}
```

### Atributos e coleções

| Atributo | Explicação |
| --- | --- |
| `dinheiro` | Saldo disponível do cliente dentro da simulação. |
| `id` | Identificador do cliente. |
| `nome` | Nome mostrado nas telas. |
| `colecao` | Lista dos itens que aquele cliente alugou. |
| `compras` | Lista dos itens que aquele cliente comprou. |

`ArrayList` é uma implementação de lista dinâmica. Ela permite adicionar itens com `add`, remover com `remove`, verificar se um objeto está presente com `contains` e testar lista vazia com `isEmpty`.

### Por que `List<Alugavel>` e `List<Compravel>`?

```java
private List<Alugavel> colecao;
private List<Compravel> compras;
```

Essas listas usam interfaces como tipo. Isso significa que a lista de aluguéis guarda objetos que são capazes de ser alugados, e a lista de compras guarda objetos capazes de ser comprados.

Essa decisão permite escrever:

```java
public void comprarMidia(Compravel midia)
public void AlugarMidia(Alugavel midia)
```

Assim, o compilador impede operações incompatíveis. Por exemplo, `Jogo` não pode ser enviado para `AlugarMidia`, pois não implementa `Alugavel`. Isso elimina a necessidade de verificar `instanceof` dentro de `Cliente`.

### Construtor

```java
public Cliente(int id, String nome, Double dinheiro)
```

O construtor recebe os dados iniciais do cliente e cria as duas listas vazias. Cada cliente possui suas próprias listas e seu próprio saldo.

### `getNome()`

Esse getter é usado principalmente por `Aluguel.java` para preencher o menu de clientes.

### `AlugarMidia(Alugavel midia)`

Fluxo da operação:

1. chama `midia.alugar()`;
2. se a mídia já estiver alugada, `FilmeESerie` lança `MidiaJaAlugadaException`;
3. em caso de sucesso, adiciona a mídia a `colecao`;
4. desconta `valorBase` do saldo do cliente;
5. mostra o resultado em uma janela.

O trecho `try`/`catch` evita que o programa termine caso a mídia não esteja disponível:

```java
try {
    midia.alugar();
    // registra o aluguel
} catch (MidiaJaAlugadaException e) {
    // mostra o motivo da falha
}
```

Importante: o desconto do saldo ocorre somente depois de `midia.alugar()` funcionar. Se o aluguel falhar, o saldo não é alterado.

### `devolverMidia(Alugavel midia)`

Antes de devolver, o método executa:

```java
this.colecao.contains(midia)
```

Isso verifica se a mídia realmente pertence à coleção de aluguéis daquele cliente. Se pertencer, ela é devolvida, removida da lista e uma mensagem é mostrada. Caso contrário, o programa informa que aquele cliente não possui o item alugado.

No modelo atual, devolver uma mídia não devolve o valor do aluguel; apenas torna a mídia disponível outra vez.

### `comprarMidia(Compravel midia)`

O método consulta `midia.isVendido()` antes de registrar a compra. Quando a mídia ainda está disponível:

1. chama `comprar()`;
2. adiciona a mídia a `compras`;
3. desconta o preço do saldo;
4. exibe a confirmação.

Se estiver vendida, a operação é recusada. Como o mesmo objeto de mídia é compartilhado entre os clientes, uma compra feita por `San` impede que `Vector` compre aquele mesmo item.

### `reembolsoMidia(Compravel midia)`

O reembolso só acontece se o item estiver na lista de compras daquele cliente. A regra financeira atual é:

```text
valor do reembolso = valorBase * 0,50
```

Em seguida o método:

1. chama `midia.reembolso()`, tornando `vendido` igual a `false`;
2. remove a mídia da lista de compras;
3. soma metade do preço ao saldo do cliente;
4. informa o valor devolvido e que a mídia está disponível novamente.

### `listarColecao()` e `listarCompras()`

Esses métodos criam uma mensagem usando `StringBuilder` e percorrem as listas com um `for-each`:

```java
for (Compravel midia : this.compras) {
    // adiciona uma linha ao texto da janela
}
```

`StringBuilder` é indicado quando um texto é montado por várias concatenações, como ocorre ao gerar uma lista com diversas linhas. Ao fim, a mensagem é exibida por `mostrarMensagem(...)`.

### `mostrarMensagem(String mensagem)`

```java
private void mostrarMensagem(String mensagem) {
    JOptionPane.showMessageDialog(null, mensagem);
}
```

Esse método centraliza a exibição de mensagens. Como ele é `private`, apenas a própria classe `Cliente` pode chamá-lo. Isso reduz repetição de código.

> Observação de arquitetura: em uma aplicação maior, a interface gráfica não ficaria dentro de `Cliente`. A classe poderia retornar resultados, e uma camada de interface mostraria as janelas. Para este projeto didático, usar `JOptionPane` diretamente deixa o funcionamento mais fácil de visualizar.

## `Aluguel.java`: ponto de entrada e menu gráfico

`Aluguel` possui o método que inicia o programa:

```java
public static void main(String[] args)
```

No início, o método cria dois clientes e três mídias:

| Variável | Objeto criado | Saldo ou informação específica |
| --- | --- | --- |
| `cliente1` | `Cliente` | San, saldo inicial de R$600,00 |
| `cliente2` | `Cliente` | Vector, saldo inicial de R$600,00 |
| `jogo1` | `Jogo` | The Last of Us, Naughty Dog, R$400,00 |
| `filme1` | `FilmeESerie` | Pulp Fiction, Tarantino, R$30,00 |
| `musica1` | `Musica` | Billie Jean, Michael Jackson, R$20,00 |

Os objetos são criados uma única vez. Portanto, o estado deles é mantido enquanto o programa estiver aberto. Se alguém compra o jogo, o atributo `vendido` daquele mesmo objeto muda para `true`.

### Vetor de ações

```java
String[] acoes = {
    "Comprar mídia",
    "Alugar mídia",
    "Devolver mídia",
    "Pedir reembolso",
    "Listar mídias alugadas",
    "Listar compras",
    "Sair"
};
```

Um vetor (`String[]`) guarda um conjunto fixo de textos. Esse vetor é passado para a janela de seleção e se torna o menu principal do sistema.

### Laço principal

```java
while (true) {
    String acao = escolherOpcao(...);
    // trata a ação escolhida
}
```

O `while (true)` mantém o menu aberto indefinidamente. A repetição só termina quando o usuário escolhe **Sair** ou fecha a janela do menu. Nesse momento, o `break` encerra o laço e o método `main` termina.

### Escolha do cliente

```java
Cliente cliente = escolherCliente(cliente1, cliente2);
```

Toda ação, exceto sair, precisa saber qual cliente irá realizá-la. O método `escolherCliente` apresenta os nomes e devolve a referência do objeto escolhido. Se o usuário cancelar, o retorno é `null`; nesse caso, `continue` volta ao início do menu sem executar nenhuma operação.

### `switch` com setas

```java
switch (acao) {
    case "Comprar mídia" -> comprarMidia(cliente, jogo1, musica1);
    case "Alugar mídia" -> alugarMidia(cliente, filme1);
    // demais casos
}
```

`switch` compara o texto selecionado no menu e encaminha para o método correspondente. A sintaxe com `->` não exige `break` em cada caso e evita a queda acidental de um caso para o seguinte.

### Métodos que escolhem uma mídia

| Método | O que apresenta | O que executa |
| --- | --- | --- |
| `comprarMidia(...)` | Jogo ou música | `cliente.comprarMidia(...)` |
| `alugarMidia(...)` | Filme/série | `cliente.AlugarMidia(...)` |
| `devolverMidia(...)` | Filme/série | `cliente.devolverMidia(...)` |
| `pedirReembolso(...)` | Jogo ou música | `cliente.reembolsoMidia(...)` |

Eles existem para não concentrar todo o menu dentro do `main`. Cada um faz uma parte pequena: apresenta opções, verifica cancelamento e chama a operação correta no cliente.

### `escolherOpcao(...)`

```java
private static String escolherOpcao(String mensagem, String titulo, String[] opcoes)
```

Esse é um método auxiliar reutilizável. Ele recebe:

| Parâmetro | Exemplo | Finalidade |
| --- | --- | --- |
| `mensagem` | `"Escolha uma ação"` | Texto exibido na janela. |
| `titulo` | `"Locadora"` | Título da janela. |
| `opcoes` | vetor `acoes` | Itens que o usuário pode escolher. |

Internamente, ele chama:

```java
JOptionPane.showInputDialog(
    null,
    mensagem,
    titulo,
    JOptionPane.QUESTION_MESSAGE,
    null,
    opcoes,
    opcoes[0]
);
```

Parâmetros importantes dessa chamada:

| Argumento | Efeito |
| --- | --- |
| `null` inicial | A janela não depende de outra janela pai. |
| `QUESTION_MESSAGE` | Mostra o ícone de pergunta. |
| `opcoes` | Preenche a lista de escolhas. |
| `opcoes[0]` | Define a primeira opção como padrão. |

`showInputDialog` retorna um `Object`, então o código faz o cast `(String)` porque todas as opções são textos. Ao cancelar a janela, o retorno é `null`. Todos os métodos verificam esse caso antes de continuar.

O método é `private static` porque:

- `private`: só é útil dentro de `Aluguel`;
- `static`: é chamado pelo `main`, que também é estático, sem criar um objeto `Aluguel`.

---

# Fluxos principais do programa

## Compra

```text
Menu -> escolher cliente -> escolher jogo ou música
     -> Cliente.comprarMidia
     -> verifica se está vendida
     -> registra compra, desconta saldo e exibe mensagem
```

## Aluguel

```text
Menu -> escolher cliente -> escolher filme
     -> Cliente.AlugarMidia
     -> FilmeESerie.alugar
     -> verifica se já está alugado
     -> registra aluguel, desconta saldo e exibe mensagem
```

## Reembolso

```text
Menu -> escolher cliente -> escolher jogo ou música
     -> Cliente.reembolsoMidia
     -> verifica se o cliente comprou o item
     -> libera a mídia e devolve 50% do preço ao saldo
```

---

# Regras de negócio implementadas

| Regra | Como o código aplica |
| --- | --- |
| Uma mídia já alugada não pode ser alugada novamente. | `FilmeESerie.alugar()` lança uma exceção. |
| Uma mídia vendida não pode ser comprada outra vez. | `comprarMidia()` consulta `isVendido()`. |
| Só quem alugou pode devolver. | `devolverMidia()` usa `colecao.contains(midia)`. |
| Só quem comprou pode pedir reembolso. | `reembolsoMidia()` usa `compras.contains(midia)`. |
| Reembolso devolve metade do preço. | Calcula `valorBase * 0.50`. |
| Cancelar uma janela não executa uma ação. | O retorno `null` é verificado nos menus. |

# Possíveis melhorias

O projeto atende ao objetivo didático, mas pode evoluir. Algumas melhorias interessantes para um estudante de LCC são:

1. **Usar `BigDecimal` para valores monetários.** `Double` pode gerar imprecisões em cálculos financeiros.
2. **Validar saldo antes de comprar ou alugar.** Atualmente, um cliente pode ficar com saldo negativo.
3. **Criar uma classe ou enum para o menu.** Isso evita comparar textos como `"Comprar mídia"` no `switch`.
4. **Separar interface e regras de negócio.** `Cliente` poderia retornar mensagens ou objetos de resultado, enquanto outra classe cuidaria do `JOptionPane`.
5. **Criar um catálogo de mídias.** Hoje as mídias são criadas diretamente no `main`; uma lista permitiria cadastrar mais itens dinamicamente.
6. **Padronizar o nome dos métodos.** Pela convenção Java, `AlugarMidia` poderia ser renomeado para `alugarMidia`, começando com letra minúscula.
7. **Sobrescrever `toString()`.** Cada mídia poderia definir sua própria representação textual para facilitar a exibição nos menus.

Essas melhorias não são obrigatórias para o programa funcionar, mas ajudam a aproximar o código de uma estrutura usada em projetos maiores.
