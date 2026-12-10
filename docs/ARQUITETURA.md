# Arquitetura do Cineflix

## Fluxo de uma requisição

```mermaid
flowchart LR
    C[Cliente] -->|HTTP + Bearer token| F[SecurityFilter]
    F -->|valida JWT| T[TokenService]
    F --> CT[Controllers]
    CT -->|Request DTO → Entity| M[Mappers]
    CT --> S[Services]
    S --> R[Repositories]
    R --> DB[(PostgreSQL)]
    FW[Flyway] -->|migrations V1–V6| DB
```

## Pacotes

| Pacote | Responsabilidade |
|---|---|
| `controller` | Recebe as requisições HTTP e devolve as respostas |
| `controller.request` / `controller.response` | DTOs (records) de entrada e saída, com anotações do Swagger |
| `mapper` | Converte DTO ↔ entidade |
| `service` | Regras de negócio |
| `repository` | Acesso ao banco com Spring Data JPA |
| `entity` | Entidades JPA: `Movie`, `Category`, `Streaming`, `User` |
| `config` | Segurança, filtro JWT, Swagger e tratamento de erros |
| `exception` | Exceções da aplicação |

## Modelo de dados

```mermaid
erDiagram
    MOVIE ||--o{ MOVIE_CATEGORY : tem
    CATEGORY ||--o{ MOVIE_CATEGORY : classifica
    MOVIE ||--o{ MOVIE_STREAMING : tem
    STREAMING ||--o{ MOVIE_STREAMING : disponibiliza
    MOVIE {
        int id
        varchar title
        text description
        date release_date
        numeric rating
        timestamp created_at
        timestamp updated_at
    }
    CATEGORY {
        int id
        varchar name
    }
    STREAMING {
        int id
        varchar name
    }
    USERS {
        int id
        varchar name
        varchar email
        varchar password
    }
```

## Decisões técnicas

1. **JWT sem sessão.** A API é `STATELESS`: cada requisição traz o token, assinado com HMAC256 usando `SECRET_WORD`. Isso dispensa guardar sessão no servidor.
2. **Flyway para o banco.** As 6 tabelas são criadas por migrations versionadas (`V1` a `V6`) em vez de deixar o Hibernate gerar o schema. Assim o banco evolui de forma rastreável e igual em qualquer ambiente.
3. **DTOs separados das entidades.** Controllers recebem e devolvem records, e os mappers fazem a conversão. A senha do usuário nunca aparece numa resposta, e mudanças no banco não quebram o contrato da API.
4. **Relações N:N por id.** O filme recebe só os ids de categorias e streamings. O `MovieService` busca cada um no banco e ignora os que não existem, em vez de criar registros novos.
5. **Ambiente de desenvolvimento em Docker.** `compose.dev.yml` e `.devcontainer/` dão o mesmo Java 21 e PostgreSQL 14 para qualquer pessoa, sem instalar nada além do Docker.
