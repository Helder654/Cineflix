# API do Cineflix

URL base local: `http://localhost:8080`

Swagger UI: `http://localhost:8080/swagger-ui/index.html`

Todas as rotas, exceto `register` e `login`, exigem o cabeçalho:

```
Authorization: Bearer <token>
```

Sem token válido, a API responde `403 Forbidden`.

## Autenticação

### POST /cineflix/auth/register

Cria um usuário. A senha é salva com BCrypt.

Requisição:

```json
{
  "name": "Maria",
  "email": "maria@email.com",
  "password": "123456"
}
```

Resposta `201 Created`:

```json
{
  "id": 1,
  "name": "Maria",
  "email": "maria@email.com"
}
```

### POST /cineflix/auth/login

Requisição:

```json
{
  "email": "maria@email.com",
  "password": "123456"
}
```

Resposta `200 OK`:

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

O token vale 24 horas. Email ou senha errados devolvem `400 Bad Request` com a mensagem `Usuario ou senha invalida`.

## Filmes

### POST /cineflix/movie

`categories` e `streamings` são listas de ids já cadastrados. Ids que não existem são ignorados. A data usa o formato `dd/MM/yyyy`.

Requisição:

```json
{
  "title": "Matrix",
  "description": "Um hacker descobre a verdade sobre a realidade.",
  "releaseDate": "31/03/1999",
  "rating": 9.0,
  "categories": [1, 2],
  "streamings": [1]
}
```

Resposta `200 OK`:

```json
{
  "id": 1,
  "title": "Matrix",
  "description": "Um hacker descobre a verdade sobre a realidade.",
  "releasedate": "31/03/1999",
  "rating": 9.0,
  "categories": [
    { "id": 1, "name": "Ação" },
    { "id": 2, "name": "Ficção científica" }
  ],
  "streamings": [
    { "id": 1, "name": "Netflix" }
  ]
}
```

Sem `title`, a resposta é `400 Bad Request`:

```json
{
  "title": "Titulo do filme e obrigatorio"
}
```

### GET /cineflix/movie

Resposta `200 OK`: lista de filmes no mesmo formato acima.

### GET /cineflix/movie/{id}

Resposta `200 OK` com o filme, ou `404 Not Found`.

### GET /cineflix/movie/search?category=1,2

Devolve os filmes que têm pelo menos uma das categorias informadas, sem repetição.

Resposta `200 OK`: lista de filmes.

### PUT /cineflix/movie/{id}

Mesmo corpo do `POST`. Substitui título, descrição, nota, categorias e streamings.

Resposta `200 OK` com o filme atualizado, ou `404 Not Found`.

### DELETE /cineflix/movie/{id}

Resposta `204 No Content`, ou `404 Not Found`.

## Categorias

### POST /cineflix/category

Requisição:

```json
{ "name": "Ação" }
```

Resposta `201 Created`:

```json
{ "id": 1, "name": "Ação" }
```

Sem `name`: `400 Bad Request` com `{ "name": "Nome da categoria e obrigatorio" }`.

### GET /cineflix/category

Resposta `200 OK`:

```json
[
  { "id": 1, "name": "Ação" },
  { "id": 2, "name": "Ficção científica" }
]
```

### GET /cineflix/category/{id}

Resposta `200 OK` com a categoria, ou `404 Not Found`.

### DELETE /cineflix/category/{id}

Resposta `204 No Content`, ou `404 Not Found`.

## Streamings

### POST /cineflix/streaming

Requisição:

```json
{ "name": "Netflix" }
```

Resposta `201 Created`:

```json
{ "id": 1, "name": "Netflix" }
```

Sem `name`: `400 Bad Request` com `{ "name": "Nome do streaming e obrigatorio" }`.

### GET /cineflix/streaming

Resposta `200 OK`: lista de streamings.

### GET /cineflix/streaming/{id}

Resposta `200 OK` com o streaming, ou `404 Not Found`.

### DELETE /cineflix/streaming/{id}

Resposta `204 No Content`, ou `404 Not Found`.
