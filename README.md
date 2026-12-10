# Cineflix

API REST para montar um catálogo de filmes: cada filme tem suas categorias e as plataformas de streaming onde está disponível. O acesso é protegido por login com JWT.

O projeto foi criado para praticar desenvolvimento back-end: APIs REST, persistência, segurança e organização em camadas.

<!-- adicionar print do Swagger -->

## Funcionalidades

- Cadastrar, listar, editar e excluir filmes, com título, descrição, data de lançamento e nota
- Ligar cada filme a várias categorias e a várias plataformas de streaming
- Buscar filmes por uma ou mais categorias
- Cadastrar e excluir categorias e plataformas de streaming
- Criar conta e fazer login; as rotas do catálogo só respondem com token válido
- Senhas guardadas criptografadas (BCrypt)

## Tecnologias

| Tecnologia | Versão |
|---|---|
| Java | 21 |
| Spring Boot (Web MVC, Data JPA, Security, Validation) | 4.1.1 |
| java-jwt (Auth0) | 4.4.0 |
| PostgreSQL | 14 (imagem Docker) |
| Flyway | gerenciado pelo Spring Boot |
| springdoc-openapi (Swagger UI) | 3.1.1 |
| Lombok | gerenciado pelo Spring Boot |
| JUnit 5 + Mockito + AssertJ | gerenciados pelo Spring Boot |
| Docker Compose / Dev Container | — |

## Como rodar

### Pré-requisitos

- Docker e Docker Compose
- Ou: Java 21 e um PostgreSQL acessível (o Maven Wrapper `./mvnw` já vem no projeto)

### Variáveis de ambiente

Copie o arquivo de exemplo e preencha os valores:

```bash
cp .env.example .env
```

| Variável | Para que serve |
|---|---|
| `POSTGRES_DB` | Nome do banco |
| `POSTGRES_USER` | Usuário do banco |
| `POSTGRES_PASSWORD` | Senha do banco |
| `APP_PORT` | Porta da API na sua máquina (padrão 8080) |
| `SECRET_WORD` | Segredo usado para assinar os tokens JWT |

### Opção 1: Docker Compose

O `compose.dev.yml` sobe o PostgreSQL e um container de desenvolvimento com Java 21, com o código montado em `/workspace`.

```bash
docker compose -f compose.dev.yml up -d --build
docker compose -f compose.dev.yml exec dev ./mvnw spring-boot:run
```

A API fica em `http://localhost:8080` (ou na porta definida em `APP_PORT`). O Flyway cria as tabelas na primeira execução.

O mesmo ambiente pode ser aberto como **Dev Container** no VS Code (pasta `.devcontainer/`).

### Opção 2: Maven na sua máquina

Com o PostgreSQL do Compose rodando (exposto em `localhost:5433`):

```bash
docker compose -f compose.dev.yml up -d postgres

export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/cineflix
export SPRING_DATASOURCE_USERNAME=cineflix
export SPRING_DATASOURCE_PASSWORD=sua-senha
export SECRET_WORD=um-segredo-qualquer

./mvnw spring-boot:run
```

Sem essas variáveis, a aplicação tenta `localhost:5432` com usuário e senha `postgres` (valores do `application.yaml`).

## API

Documentação interativa (Swagger UI): `http://localhost:8080/swagger-ui/index.html`

| Método | Rota | Descrição | Token |
|---|---|---|---|
| POST | `/cineflix/auth/register` | Criar conta | não |
| POST | `/cineflix/auth/login` | Fazer login e receber o token | não |
| GET | `/cineflix/movie` | Listar filmes | sim |
| GET | `/cineflix/movie/{id}` | Buscar filme por id | sim |
| GET | `/cineflix/movie/search?category=1,2` | Buscar filmes por categorias | sim |
| POST | `/cineflix/movie` | Cadastrar filme | sim |
| PUT | `/cineflix/movie/{id}` | Editar filme | sim |
| DELETE | `/cineflix/movie/{id}` | Excluir filme | sim |
| GET / POST | `/cineflix/category` | Listar / cadastrar categorias | sim |
| GET / DELETE | `/cineflix/category/{id}` | Buscar / excluir categoria | sim |
| GET / POST | `/cineflix/streaming` | Listar / cadastrar streamings | sim |
| GET / DELETE | `/cineflix/streaming/{id}` | Buscar / excluir streaming | sim |

Envie o token no cabeçalho `Authorization: Bearer <token>`.

Exemplos de requisição e resposta: [docs/API.md](docs/API.md). Camadas e decisões técnicas: [docs/ARQUITETURA.md](docs/ARQUITETURA.md).

## Testes

10 testes de unidade com JUnit 5 e Mockito, sem banco de dados:

```bash
./mvnw test -Dtest='MovieServiceTest,UserServiceTest,AuthServiceTest,TokenServiceTest'
```

| Classe | Testes | O que verifica |
|---|---|---|
| `MovieServiceTest` | 4 | Salvar filme ignorando categorias e streamings inexistentes; editar filme existente; editar filme inexistente; busca por categorias |
| `UserServiceTest` | 1 | A senha é criptografada antes de ir para o banco |
| `AuthServiceTest` | 2 | Login com email existente e inexistente |
| `TokenServiceTest` | 3 | Token válido é aceito; token malformado ou assinado com outro segredo é recusado |

O teste `CineflixApplicationTests` (`./mvnw test`) sobe a aplicação inteira e precisa do PostgreSQL rodando.

## Próximos passos

- Corrigir a leitura do id do usuário no token (claim `useId` → `userId`)
- Atualizar a data de lançamento no `PUT /cineflix/movie/{id}` (hoje o método altera `createdAt`)
- Fazer `User.getUsername()` devolver o email
- Retornar `201 Created` ao cadastrar filme
- Validar os campos de cadastro de usuário e impedir email repetido
- Testes de integração dos controllers com Testcontainers
- Pipeline de CI com GitHub Actions

## Autor

**Hélder Augusto Gonçalves Ferreira**

- LinkedIn: [linkedin.com/in/helder-augusto-goncalves-ferreira-7002b31a1](https://www.linkedin.com/in/helder-augusto-goncalves-ferreira-7002b31a1)
- GitHub: [github.com/Helder654](https://github.com/Helder654)
