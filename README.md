# Locadora de Mídias em Java

Trabalho da disciplina de **Linguagem de Programação** (Licenciatura em Computação, UFPB, Campus IV).

O programa simula uma locadora em que clientes podem **comprar**, **alugar**, **devolver** e **pedir reembolso** de mídias (jogos, músicas, filmes e séries). Toda a interação é feita por **janelas do `JOptionPane`**, sem digitar nada no console.

---

## 1. O que o exercício pede e onde cada item está

| Requisito | Onde foi atendido |
|---|---|
| Classe abstrata com atributos, getters e setters | `Midia` |
| Segundo construtor (sobrecarga) | `Midia(int, String, Double)` |
| `toString()`, `equals()` e `hashCode()` | `Midia` |
| Herança | `Jogo`, `Musica` e `FilmeESerie` estendem `Midia` |
| Interfaces | `Alugavel`, `Compravel` e `LocadoraService` |
| Interface de serviço com 4 ou mais métodos | `LocadoraService` (5 métodos) |
| Exceção própria | `MidiaJaAlugadaException` |
| Armazenamento com `List` | `LocadoraServiceImpl` (`List<Midia>`), mais as listas do `Cliente` |
| Menu com `JOptionPane` | `Aluguel` |

---

## 2. Estrutura do projeto

```
src/
├── Produtos/
│   ├── Midia.java                    (classe abstrata)
│   ├── Jogo.java
│   ├── Musica.java
│   ├── FilmeESerie.java
│   ├── Alugavel.java                 (interface)
│   ├── Compravel.java                (interface)
│   ├── MidiaJaAlugadaException.java  (exceção)
│   ├── LocadoraService.java          (interface de serviço)
│   └── LocadoraServiceImpl.java      (implementação do serviço)
└── Negociar/
    ├── Cliente.java
    └── Aluguel.java                  (main + menu)
```

O código é dividido em dois pacotes:

- **`Produtos`**: tudo que representa os produtos da locadora e as regras do acervo.
- **`Negociar`**: quem negocia (o `Cliente`) e o programa principal (`Aluguel`).

---

## 3. Conceitos de LP usados no trabalho

### 3.1 Classe abstrata
`Midia` é `abstract` porque não faz sentido existir uma mídia "genérica". Existe um jogo, uma música ou um filme. Ela guarda o que é comum a todos (`id`, `nome`, `valorBase`, `alugado`) e declara o método abstrato `getDescricao()`, que cada filha é obrigada a implementar do seu jeito.

### 3.2 Herança
`Jogo`, `Musica` e `FilmeESerie` usam `extends Midia`. Elas reaproveitam atributos e métodos da classe mãe e acrescentam o que é só delas (`empresa`, `autor`, `diretor`). O construtor da filha chama o da mãe com `super(...)`.

### 3.3 Interfaces
Uma interface é um **contrato**: lista os métodos que a classe promete ter, sem dizer como funcionam.

- `Alugavel` promete `alugar()`, `devolver()` e `isAlugado()`, além dos métodos de consulta `getId()`, `getNome()`, `getDescricao()` e `getValorBase()`.
- `Compravel` promete `comprar()`, `reembolso()` e `isVendido()`, além dos mesmos métodos de consulta.

Uma classe pode estender apenas uma classe, mas pode implementar várias interfaces. Por isso `FilmeESerie` é `Midia` e também `Alugavel`, enquanto `Jogo` e `Musica` são `Midia` e também `Compravel`.

### 3.4 Polimorfismo
Um método que recebe `Alugavel` aceita qualquer objeto que cumpra o contrato. O `Cliente` não precisa saber se é filme ou série, só chama `alugar()`. Da mesma forma, o `Aluguel` declara `LocadoraService locadora = new LocadoraServiceImpl();`: a variável é do tipo da interface e o objeto é da implementação.

### 3.5 Sobrecarga de construtores
`Midia` tem dois construtores com a mesma assinatura de nome mas parâmetros diferentes:

```
public Midia(int id, String nome, Double valorBase, boolean alugado) { ... }

public Midia(int id, String nome, Double valorBase) {
    this(id, nome, valorBase, false);   // toda mídia nova começa disponível
}
```

O `this(...)` chama o outro construtor, evitando repetir código.

### 3.6 `toString()`, `equals()` e `hashCode()`
Todas as classes herdam esses métodos de `Object`, mas a versão padrão não serve:

- **`toString()`** define como o objeto aparece em texto. O padrão mostraria algo como `Produtos.Jogo@1b6d3586`. Na `Midia` o resultado é do tipo `Jogo{id=1, nome=The Last of Us, valorBase=..., alugado=false}`.
- **`equals()`** define quando duas mídias são "a mesma". Aqui, duas mídias são iguais se forem **do mesmo tipo e tiverem o mesmo `id`**.
- **`hashCode()`** deve ser coerente com o `equals()`: objetos iguais precisam ter o mesmo hash. Por isso os dois são sempre sobrescritos juntos.

O `equals()` é usado na prática: `List.contains()` e `List.remove()` dependem dele para encontrar a mídia.

### 3.7 Exceção personalizada
`MidiaJaAlugadaException` estende `RuntimeException` (exceção *unchecked*, o compilador não obriga a tratar). Ela existe para representar um erro do nosso domínio: tentar alugar o que já está alugado.

- **`throw`** lança a exceção (feito em `FilmeESerie.alugar()` e em `LocadoraServiceImpl.alugarMidia()`).
- **`throws`** na assinatura do método avisa que ele pode lançá-la.
- **`try/catch`** captura e trata, mostrando uma janela de erro em vez de derrubar o programa.

### 3.8 Coleções (`List` e `ArrayList`)
Uma `List` guarda objetos em ordem e cresce sozinha (ao contrário de um vetor). Usamos `List<Midia>` com `ArrayList`, e o `<Midia>` (generics) garante que só entram mídias na lista.

### 3.9 *Cast* (conversão de tipo)
O `JOptionPane.showInputDialog` devolve um `Object`. Por isso o `Aluguel` converte o resultado para `String` com um *cast* `(String)`. Já nas listas com *generics* (`List<Cliente>`, `List<Alugavel>`, `List<Compravel>`) o compilador já sabe o tipo de cada elemento, então não é preciso converter na mão.

### 3.10 Encapsulamento
Os atributos são `private` e só são acessados por getters e setters, o que protege o estado do objeto.

---

## 4. Explicação classe por classe

### `Midia` (classe abstrata)
Atributos: `id`, `nome`, `valorBase`, `alugado`. Tem os dois construtores, os getters e setters, o `getDescricao()` abstrato e os métodos `toString()`, `equals()` e `hashCode()`.

### `Jogo` e `Musica` (implementam `Compravel`)
Cada uma tem um atributo próprio (`empresa` no jogo, `autor` na música) e um campo `vendido`.

- `comprar()`: marca a mídia como vendida.
- `reembolso()`: volta `vendido` para `false`, deixando a mídia disponível de novo.
- `isVendido()`: informa se já foi vendida.
- `getDescricao()`: devolve um texto como "da empresa Naughty Dog".

### `FilmeESerie` (implementa `Alugavel`)
Tem o atributo `diretor`.

- `alugar()`: se `isAlugado()` já for verdadeiro, lança `MidiaJaAlugadaException` com a mensagem "*nome* já está alugada."; senão, faz `setAlugado(true)`.
- `devolver()`: faz `setAlugado(false)`.

### `Alugavel` e `Compravel` (interfaces)
Só declaram métodos.

- `Alugavel`: `alugar()`, `devolver()`, `isAlugado()`, `getId()`, `getNome()`, `getDescricao()` e `getValorBase()`.
- `Compravel`: `comprar()`, `reembolso()`, `isVendido()`, `getId()`, `getNome()`, `getDescricao()` e `getValorBase()`.

Os métodos de consulta (`getId()`, `getNome()` etc.) já existem em `Midia`, então as classes filhas cumprem o contrato sem código extra. Eles estão na interface para que quem recebe um `Alugavel` ou um `Compravel` (o serviço, o `Cliente` e o menu) consiga ler id, nome e valor, ou perguntar `isAlugado()`, sem precisar conhecer a classe `Midia`.

### `MidiaJaAlugadaException`
Recebe uma mensagem no construtor e repassa para a `RuntimeException` com `super(mensagem)`. A mensagem depois é lida com `getMessage()`.

### `LocadoraService` (interface de serviço)

```
public interface LocadoraService {
    void cadastrarMidia(Midia midia);
    List<Midia> listarMidias();
    Midia buscarPorId(int id);
    void alugarMidia(Alugavel midia) throws MidiaJaAlugadaException;
    void devolverMidia(Alugavel midia);
}
```

Define **o que** a locadora sabe fazer, sem dizer **como**.

| Método | Função |
|---|---|
| `cadastrarMidia` | adiciona uma mídia ao acervo |
| `listarMidias` | devolve todas as mídias |
| `buscarPorId` | procura uma mídia pelo id |
| `alugarMidia` | valida o aluguel e lança exceção se já estiver alugada |
| `devolverMidia` | valida a devolução (a mídia não pode ser nula) |

### `LocadoraServiceImpl` (implementação)
Implementa a interface e guarda o acervo em `private List<Midia> midias = new ArrayList<>();`.

- `cadastrarMidia`: recusa mídia nula e ids repetidos (`IllegalArgumentException`) e usa `contains()`, que depende do `equals()` da `Midia`.
- `listarMidias`: devolve **uma cópia** da lista (`new ArrayList<>(midias)`), assim quem chama não consegue mexer na lista interna.
- `buscarPorId`: percorre a lista com `for` e devolve a mídia com o id procurado, ou `null` se não achar.
- `alugarMidia`: recusa mídia nula (`IllegalArgumentException`, "Mídia inválida.") e, se `isAlugado()` for verdadeiro, lança `MidiaJaAlugadaException` com a mensagem "*nome* já está alugada.". Como usa só a interface `Alugavel`, não precisa conhecer a classe `Midia`.
- `devolverMidia`: só recusa mídia nula. A devolução de verdade é feita pelo `Cliente`.
- `verificarCadastro` (método privado): confere se o objeto é uma `Midia` e se está na lista (`instanceof` + `contains`). Ele já está pronto, mas ainda não é chamado por nenhum outro método da classe.

> **Decisão de projeto:** o serviço **valida** e o `Cliente` **efetiva** (cobra, marca como alugada e mostra a mensagem). Se o serviço também chamasse `alugar()`, a mídia seria alugada duas vezes e daria erro.

### `Cliente`
Atributos: `id`, `nome`, `dinheiro`, `colecao` (mídias alugadas) e `compras` (mídias compradas), as duas últimas como `List`.

| Método | O que faz |
|---|---|
| `AlugarMidia` | chama `alugar()`, cobra o valor, guarda na coleção e mostra o saldo. Se vier `MidiaJaAlugadaException`, mostra "ERRO NO ALUGUEL" |
| `devolverMidia` | se a mídia está na coleção, chama `devolver()` e remove da lista; senão, mostra erro |
| `comprarMidia` | se a mídia ainda não foi vendida, chama `comprar()`, cobra e guarda em `compras`; senão, mostra erro |
| `reembolsoMidia` | se a mídia está em `compras`, chama `reembolso()` e devolve **50%** do valor; senão, mostra erro |
| `getDinheiro` | devolve o saldo do cliente (o menu usa para mostrar o saldo ao escolher o cliente) |
| `listarColecao` / `listarCompras` | montam um texto com um `StringBuilder` e mostram numa janela |
| `mostrarMensagem` (privado) | encapsula o `JOptionPane.showMessageDialog` |

### `Aluguel` (menu e `main`)
No `main`, o programa:

1. cria dois clientes (Ana e Carlos), guardados em uma `List<Cliente>`;
2. cria três mídias: o jogo *The Last of Us*, o filme *Pulp Fiction* e a música *Bohemian Rhapsody*;
3. cria o serviço e cadastra as mídias:

```
LocadoraService locadora = new LocadoraServiceImpl();
locadora.cadastrarMidia(jogo1);
locadora.cadastrarMidia(filme1);
locadora.cadastrarMidia(musica1);
```

4. monta duas listas para o menu: uma de `Alugavel` (o filme) e outra de `Compravel` (o jogo e a música).

Depois entra em um laço com o menu e um `switch` sobre o texto escolhido. As opções são: Comprar mídia, Alugar mídia, Devolver mídia, Pedir reembolso, Listar mídias alugadas, Listar compras, Listar acervo, Buscar mídia por ID e Sair. As ações de comprar, alugar, devolver e reembolsar ficam direto dentro do `switch`, chamando os métodos do `Cliente` (e, no aluguel e na devolução, antes o serviço). O laço termina quando o usuário escolhe "Sair" ou fecha a janela.

Métodos auxiliares:

- `escolherOpcao`: abre um `JOptionPane.showInputDialog` com uma lista de opções e devolve o texto escolhido.
- `escolherCliente`: mostra os clientes com o saldo, como `Ana (Saldo: R$ ...)`, e devolve o escolhido.
- `escolherAlugavel` e `escolherCompravel`: mostram as mídias da lista recebida no formato `[id] nome - R$ valor` e devolvem a escolhida.
- `listarAcervo`: pede `locadora.listarMidias()` e monta o texto "=== ACERVO DA LOCADORA ===" com as mídias cadastradas.
- `buscarPorId`: lê o id digitado, usa `locadora.buscarPorId()` e mostra a mídia (usando o `toString()` dela). Trata `NumberFormatException` se o usuário digitar letras.

> **Atenção:** o serviço guarda e consulta o acervo (cadastrar, listar, buscar) e valida aluguel e devolução. Já as opções que aparecem nas janelas de comprar e alugar vêm das listas montadas no `main`.

---

## 5. Fluxo de um aluguel (passo a passo)

1. O usuário escolhe **Alugar mídia** no menu.
2. `escolherCliente` pergunta quem está alugando.
3. `escolherAlugavel` mostra as mídias alugáveis da lista montada no `main`.
4. `locadora.alugarMidia(midia)` confere se a mídia não é nula e se já está alugada. Se estiver, lança `MidiaJaAlugadaException`.
5. Se passou, `cliente.AlugarMidia(midia)` cobra o valor, chama `alugar()` e mostra o saldo.
6. Se a exceção foi lançada, o `catch` em `Aluguel` mostra a janela "ERRO NO ALUGUEL".

```
try {
    locadora.alugarMidia(midia);   // 1) o serviço valida
    cliente.AlugarMidia(midia);    // 2) o cliente efetiva
} catch (MidiaJaAlugadaException e) {
    JOptionPane.showMessageDialog(null, "ERRO NO ALUGUEL\n\n" + e.getMessage());
}
```

---

## 6. Por que separar em serviço, cliente e menu?

Cada classe cuida de uma coisa só (**responsabilidade única**):

- `Aluguel` só conversa com o usuário.
- `LocadoraService` guarda o acervo e valida.
- `Cliente` cuida do dinheiro e do que é dele.
- As classes de mídia só representam os dados.

Como o menu depende da **interface** `LocadoraService` e não da implementação, dá para trocar o armazenamento (por exemplo, por um banco de dados) sem mexer no menu.

---

## 7. Como compilar e executar

Com o JDK instalado, na pasta `src`:

```bash
javac -d out Produtos/*.java Negociar/*.java
java -cp out Negociar.Aluguel
```

No NetBeans, Eclipse ou IntelliJ, basta executar a classe `Aluguel` (é ela que tem o `main`).

---

## 8. Ideias para melhorar depois

- Criar uma interface gráfica completa (Swing ou JavaFX) no lugar dos `JOptionPane`.
- Persistir o acervo em arquivo ou banco de dados.
- Permitir cadastrar novas mídias pelo menu.
- Fazer o `devolverMidia` do serviço também controlar quem está com cada mídia.
