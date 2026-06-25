# Sistema Biblioteca

Projeto de teste técnico para cadastro e gerenciamento de acervo bibliotecário. Uma aplicação desktop Java com interface Swing que se conecta à API pública da OpenLibrary para buscar dados de livros pelo ISBN e permite importação em lote via CSV.

O banco H2 é criado em memória ao iniciar. Dados iniciais (autores e editoras) são carregados automaticamente via `import.sql`. Nada precisa ser configurado — baixou, compilou, rodou.

## Funcionalidades

- **CRUD completo** de livros com tela de listagem e formulário separado para inclusão/edição
- **Pesquisa unificada** por qualquer campo (título, ISBN, editora, autor, data) em uma única caixa de texto
- **Busca automática por ISBN**: informa o ISBN e o sistema preenche título, autores, editora e data consultando a [OpenLibrary API](https://openlibrary.org/dev/docs/api/books). Campos não encontrados ficam em branco
- **Importação CSV**: arquivo delimitado por `;` com cabeçalho. Se o livro já existir (por ISBN, depois por título), os dados são atualizados em vez de duplicados
- **Download de modelo CSV**: o próprio sistema gera um arquivo template com exemplos
- **Livros semelhantes**: associação entre livros do acervo, com validação para evitar auto-referência e duplicatas
- **Feedback visual**: a busca por ISBN roda em background com `SwingWorker` e exibe um progressbar indeterminado

## Stack

Java 17 com Hibernate 6 + Jakarta JPA 3 em banco H2 embarcado. Escolhi H2 por eliminar qualquer setup de banco externo — o avaliador só precisa do Maven. A interface é Swing puro (sem SceneBuilder ou geradores visuais), organizada em camadas tradicionais: entidade → repositório genérico → serviço com validação → controller como fachada → visão.

Algumas bibliotecas complementares: Lombok (getter/setter/builder), Jackson (JSON da API), Apache Commons CSV (parser do CSV), JDatePicker (calendário na tela), JUnit 5 + Mockito (testes dos serviços).

## Limitações conhecidas

- O banco H2 é volátil (em memória). Dados são perdidos ao fechar a aplicação. Para produção, trocaria o `persistence.xml` para apontar para PostgreSQL ou MySQL.
- A pesquisa por data na busca unificada usa a função `TO_CHAR` do H2 — funciona no H2 mas não é portável para outros bancos.
- O `EntityManager` é compartilhado (escopo aplicação) em vez de criado por operação. Funciona porque o Swing serializa eventos na EDT, mas não é thread-safe para cenários concorrentes.

## Estrutura de pacotes

```
entity/        → Entidades JPA (Livro, Autor, Editora)
repository/    → CRUD genérico com AbstractRepository<T, ID>
service/       → Regras de negócio e validações
controller/    → Fachada que traduz exceções em mensagens para a UI
integration/   → Cliente HTTP para a OpenLibrary API
dto/           → Objetos de transferência (API response, CSV row, resultado)
view/          → Interface Swing (painéis, diálogos, table models)
util/          → Utilitários (JPA, parsing de datas)
exception/     → IsbnDuplicadoException, IntegracaoException
```

## Formato do CSV

Delimitador `;`, cabeçalho obrigatório:

```
Titulo;ISBN;Editora;Data;Autores
Clean Code;9780132350884;Prentice Hall;01/08/2008;Robert C. Martin
O Hobbit;;HarperCollins;10/07/2019;J.R.R. Tolkien
```
