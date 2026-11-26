# Objetivos

---

## Geral:
  Desenvolver um sistema desktop para o gerenciamento de produtos e kits da padaria "Creme & Café".

## Requisitos:

- O usuário deve ser capaz de realizar o cadastro de produtos individuais.
- O usuário deve ser capaz de realizar a exclusão de produtos e kits de produtos.
- O usuário deve ser capaz de realizar o cadastro de kits de produtos.
- O sistema deve ser capaz de mostrar todos os pedidos cadastrados na memória.
- O sistema deve ser capaz de salvar os produtos em um arquivo memória.

# Roadmap

---

- [X] Escolher o que será feito
- [X] Descrever o que será feito
- [X] Separar as partes
- [X] Modelar o diagrama de classes
- [X] Implementar o sistema

# Funcionamento do sistema

---

## Como executar

O sistema possui duas interfaces, escolhidas por argumento na hora de iniciar. Todos os comandos abaixo devem ser executados **na raiz do projeto** (a pasta que contém `src`), porque o arquivo de memória usa um caminho relativo a ela.

**1. Compilar**

Linux / macOS:
```
javac -d out $(find src -name "*.java")
```

Windows (Prompt de Comando):
```
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
```

**2. Executar**

```
java -cp out bootstrap.Main            # sem argumento: inicia no terminal
java -cp out bootstrap.Main terminal   # interface de terminal
java -cp out bootstrap.Main gui        # interface gráfica (Swing)
```

Em uma IDE (IntelliJ, Eclipse, VS Code), basta executar a classe `bootstrap.Main` e informar `terminal` ou `gui` no campo de argumentos do programa (*Program arguments*).

Ao iniciar, o sistema carrega os produtos salvos no arquivo de memória. Se o arquivo não puder ser lido ou estiver corrompido, a mensagem `Erro ao iniciar o sistema: ...` é exibida e o programa é encerrado.

## Arquitetura em camadas

O código é dividido em cinco pacotes, e cada camada só conhece a camada logo abaixo dela:

| Pacote | Responsabilidade | Classes |
|---|---|---|
| `bootstrap` | Ponto de entrada. Monta as peças e escolhe a interface. | `Main` |
| `presentation` | Contrato das telas. | `ViewSoftware` (interface) |
| `presentation.gui` | Interface gráfica (Swing). Não contém regra de negócio. | `ViewGUI` |
| `presentation.textual` | Interface de terminal. Não contém regra de negócio. | `ViewTerminal` |
| `application` | Casos de uso do sistema e contrato de persistência. | `ProductService`, `ProductRepository` (interface) |
| `domain` | Entidades e regras próprias dos produtos. | `BakeryProduct` (abstrata), `Product`, `ProductKit` |
| `infrastructure` | Armazenamento em memória e em arquivo. | `MemoryManager`, `FileManager` |

Pontos de projeto:

- **Polimorfismo:** `Product` e `ProductKit` herdam de `BakeryProduct`, então o sistema trata produtos individuais e kits da mesma forma (listagem, exclusão, composição).
- **Inversão de dependência:** `ProductService` depende da interface `ProductRepository`, não de `MemoryManager`. O armazenamento pode ser trocado sem alterar a regra de negócio.
- **Singleton:** `MemoryManager` possui uma única instância, obtida por `getInstance()`, que guarda a lista de produtos em memória.
- **Interface de visão:** `ViewGUI` e `ViewTerminal` implementam `ViewSoftware`, então as duas telas oferecem as mesmas operações sobre o mesmo serviço.

## Funcionalidades

### Listar produtos
Exibe todos os produtos e kits cadastrados com tipo, nome, descrição, preço e quantidade. Para kits, a descrição também mostra os itens que o compõem. Se não houver nada cadastrado, o sistema informa isso.

### Cadastrar produto
Campos: **nome** (obrigatório), **descrição** (opcional), **preço** (obrigatório) e **quantidade** (obrigatória). O produto é salvo na memória e no arquivo imediatamente.

### Cadastrar kit
Campos: **nome** (obrigatório), **descrição** (opcional) e a seleção dos **itens** que compõem o kit, escolhidos entre os produtos já cadastrados. É necessário ter ao menos um produto cadastrado para montar um kit.

### Excluir produto ou kit
O usuário escolhe um item da lista e confirma a exclusão. Produtos e kits são excluídos pela mesma operação.

## Regras de negócio

### Identificação
- Todo produto e todo kit recebe automaticamente um identificador único (UUID) ao ser criado. O usuário não informa nem altera esse valor.

### Produto individual
- O **nome** não pode ser vazio. Espaços no início e no fim são removidos.
- A **descrição** é opcional. Quando omitida, é tratada como texto vazio.
- O **preço** deve ser um número válido maior ou igual a zero. Valores negativos, `NaN` e infinito são recusados.
- A **quantidade** deve ser um número inteiro maior ou igual a zero.
- Na interface gráfica, o preço aceita vírgula ou ponto como separador decimal (`12,50` ou `12.50`).

### Kit de produtos
- O **nome** não pode ser vazio.
- Um kit precisa ter **pelo menos um item**.
- Um kit **não pode conter a si mesmo**, e itens nulos são recusados.
- Como o kit é composto por `BakeryProduct`, um kit também pode conter outros kits.
- O **preço do kit nunca é digitado**: ele é sempre a **soma dos preços dos itens**. Se o preço de um item for alterado, o preço do kit acompanha.
- A **quantidade do kit** é a quantidade de kits que dá para montar: o **menor estoque entre os itens**. Um kit sem itens tem quantidade zero.

### Exclusão
- Só é possível excluir um produto que existe. Caso contrário, o sistema informa `Produto não encontrado.`
- **Um produto que faz parte de um kit não pode ser excluído.** O sistema bloqueia a operação e informa o nome do kit que o utiliza. Para excluí-lo, é preciso excluir o kit antes.
- Excluir um kit remove apenas o kit. Os produtos que o compõem permanecem cadastrados.

### Tratamento de erros
- Na interface gráfica, quando o preenchimento está incorreto, a janela **permanece aberta** e uma caixa vermelha lista **todos os problemas de uma vez**, com o valor informado e um exemplo do formato esperado. O usuário corrige e tenta novamente sem perder o que digitou.
- Erros vindos das regras de negócio são exibidos no formato `Não foi possível <ação>. Motivo: <explicação>`.
- Falhas de leitura ou gravação do arquivo são exibidas com o detalhe do problema e a orientação de verificar a pasta e as permissões.

## Persistência

Os produtos ficam em uma lista na memória e são gravados em um arquivo de texto a cada cadastro ou exclusão.

- **Arquivo:** `src/infrastructure/MemoryCremeCafe.txt`, com caminho relativo à pasta de onde o programa é executado. A pasta é criada automaticamente se não existir.
- **Carga:** o arquivo é lido uma única vez, na inicialização. Se ele não existir, o sistema começa vazio.
- **Formato:** uma linha por item, com campos separados por `|`:

```
PRODUCT|id|nome|descricao|preco|quantidade
KIT|id|nome|descricao|idItem1,idItem2,...
```

- Os caracteres `\`, `|` e as quebras de linha dentro dos textos são escapados, então nomes e descrições podem conter esses símbolos sem quebrar o arquivo.
- Os kits são gravados **depois** dos itens que contêm, para que, na leitura, cada item já exista quando o kit for reconstruído.
- Um kit guarda apenas os **ids** dos seus itens, não uma cópia deles.
- Se uma linha estiver inválida (tipo desconhecido, número de campos errado, item de kit inexistente), o sistema informa o **número da linha** com problema.

## Interface gráfica

- Todas as janelas têm tamanho fixo de **700x500**.
- A tela inicial tem quatro botões: Listar produtos, Cadastrar produto, Cadastrar kit e Excluir produto.
- As listagens são exibidas em **tabela** (Tipo, Nome, Descrição, Preço e Qtd.).
- Os formulários de cadastro têm os botões **Cancelar** e **Cadastrar**, e a exclusão tem **Cancelar** e **Excluir**. A tela de listagem tem apenas **Fechar**.
- No cadastro de kit, cada clique em uma linha da tabela marca ou desmarca o item.
- A tecla **Esc** fecha o diálogo e **Enter** aciona o botão principal.

## Diagrama de Classes

![Diagrama de classes](docs/diagrama_de_classes.png)
