# Biblioteca do Campus — API REST

Mini-projeto final de Tópicos Especiais II com Java 21, Spring Boot 4.0.9, Spring Data JPA, H2 em arquivo e Flyway.

## Como executar

Na raiz do projeto, confira a versão com `java -version` e execute `./mvnw spring-boot:run`. No PowerShell, use `.\mvnw.cmd spring-boot:run`. A API fica em `http://localhost:8080`.

Na primeira execução, o Flyway cria o esquema (V1), insere os dados de demonstração (V2) e habilita o registro de remoções com histórico (V3). A V4 garante a unicidade dos nomes de categoria independentemente de maiúsculas e minúsculas. O Hibernate valida o esquema. A pasta `data/` é ignorada pelo Git.

## Console H2

Com a aplicação em execução, abra [http://localhost:8080/h2-console](http://localhost:8080/h2-console).

| Campo | Valor |
| --- | --- |
| Driver Class | `org.h2.Driver` |
| JDBC URL | `jdbc:h2:file:./data/biblioteca` |
| User Name | `sa` |
| Password | em branco |

## Endpoints

| Método e rota | Ação ou filtros |
| --- | --- |
| `POST /categorias` | Cadastra categoria |
| `GET /categorias` | Lista categorias |
| `DELETE /categorias/{id}` | Remove categoria sem livros vinculados |
| `POST /autores` | Cadastra autor |
| `GET /autores` | Lista autores com filtro `nome` |
| `POST /livros` | Cadastra livro com `categoriaId` e `autoresIds` |
| `GET /livros` | Lista livros com filtros `titulo`, `autor`, `categoriaId` e `disponivel` |
| `GET /livros/{id}` | Consulta livro com categoria e autores |
| `PUT /livros/{id}` | Atualiza livro e ajusta estoque |
| `DELETE /livros/{id}` | Remove livro sem empréstimo ativo |
| `POST /leitores` | Cadastra leitor com endereço |
| `GET /leitores` | Lista leitores com filtros `nome` e `tipo` |
| `GET /leitores/{id}` | Consulta leitor e endereço |
| `PUT /leitores/{id}` | Atualiza leitor |
| `DELETE /leitores/{id}` | Remove leitor sem empréstimo ativo |
| `POST /emprestimos` | Registra empréstimo com `livroId` e `leitorId` |
| `GET /emprestimos` | Lista empréstimos com filtros `leitorId` e `status` |
| `GET /emprestimos/{id}` | Consulta empréstimo |
| `POST /emprestimos/{id}/devolucao` | Devolve exemplar e calcula multa |
| `GET /emprestimos/atrasados` | Lista ativos com prazo vencido |
| `GET /relatorios/livros-mais-emprestados` | Retorna o ranking com `limite` de 1 a 100 e padrão de 5 |

Cadastros retornam 201 com `Location`. Remoções retornam 204. Erros retornam `application/problem+json`.

As listagens retornam `content` e `page`. Aceitam `page` a partir de zero, `size` com padrão 20 e máximo 100, e `sort`. Exemplo:

```http
GET /livros?categoriaId=1&disponivel=true&page=0&size=2&sort=titulo,asc
```

## Decisões de projeto

- Os relacionamentos usam `LAZY` e o endereço de leitor é embutido. Os services montam DTOs dentro da transação com `open-in-view` desativado.
- `Specification.allOf()` combina os filtros de livros. A busca por autor usa `EXISTS` para preservar um resultado por livro mesmo com vários autores correspondentes.
- `@EntityGraph` carrega livro e leitor na consulta paginada de empréstimos. O ranking usa JPQL com agrupamento e projeção em DTO. O identificador do livro desempata as contagens.
- O dirty checking sincroniza estoque e empréstimo na mesma transação. O `@Version` protege o estoque. Um bloqueio na linha do leitor durante a contratação protege seu limite de empréstimos ativos.
- O YAML define prazo, limite e multa diária. A Strategy aplica a política do tipo registrado na contratação. O atraso é calculado com o `Clock`.
- Livros e leitores sem histórico são excluídos fisicamente. Com empréstimos devolvidos, a remoção é lógica para preservar o histórico e seus vínculos. ISBN e e-mail dos registros removidos logicamente continuam sujeitos à restrição de unicidade.

O projeto segue as aulas 15 a 18 do Prof. Matheus Jagi sobre JPA, mapeamento, consultas, migrations e transações.

## Testes e Postman

Execute `./mvnw verify` ou `.\mvnw.cmd verify` no PowerShell. A suíte HTTP usa H2 em memória com as mesmas migrations.

Importe a [coleção do Postman](postman/biblioteca.postman_collection.json) e execute as requisições na ordem com a API rodando. Ela cobre os endpoints, filtros, paginação e erros 400, 404 e 409. A variável `baseUrl` aponta para `http://localhost:8080`.
