# Worst Movie Award API

API RESTful para consulta da lista de indicados e vencedores da categoria Pior Filme do Golden Raspberry Awards, com foco no cálculo do produtor com maior e menor intervalo entre prêmios consecutivos.

## Tecnologias

- Java 17
- Spring Boot 4.1.0
- Spring Data JPA
- H2 Database (em memória, embarcado)
- Maven

## Como rodar a aplicação

Pré-requisitos: Java 17+ e Maven (ou use o wrapper `./mvnw` incluso no projeto).

```bash
./mvnw spring-boot:run
```

A aplicação sobe em `http://localhost:8080`.

Ao iniciar, os dados do arquivo `movielist.csv` (localizado em `src/main/resources/`) são automaticamente carregados em um banco H2 em memória. Nenhuma instalação externa é necessária.

## Endpoint principal

### `GET /movies/producers/award-intervals`

Retorna os produtores com o **maior** e o **menor** intervalo entre dois prêmios consecutivos.

**Exemplo de chamada:**
```bash
curl http://localhost:8080/movies/producers/award-intervals
```

**Exemplo de resposta:**
```json
{
  "min": [
    {
      "producer": "Producer 1",
      "interval": 1,
      "previousWin": 2008,
      "followingWin": 2009
    }
  ],
  "max": [
    {
      "producer": "Producer 2",
      "interval": 99,
      "previousWin": 1900,
      "followingWin": 1999
    }
  ]
}
```

Em caso de empate, múltiplos produtores aparecem na mesma lista (`min` ou `max`).

## Como rodar os testes de integração

```bash
./mvnw test
```

Os testes sobem o contexto completo da aplicação (`@SpringBootTest`), carregando cenários de CSV específicos (localizados em `src/test/resources/`) para validar:
- A carga correta dos dados do CSV para o banco H2.
- O cálculo de intervalos, incluindo empates, produtores com apenas uma vitória (excluídos do cálculo) e nomes de produtores compostos (ex: `"Produtor A and Produtor B"`).
- O formato exato da resposta da API.

## Acessando o banco H2 manualmente (opcional, para debug)

Com a aplicação em execução, acesse: http://localhost:8080/h2-console/

## Acessando a documentação da api

Com a aplicação em execução, acesse: http://localhost:8080/swagger-ui/index.html

## Testando a API manualmente (cURL)

Com a aplicação rodando (`mvn spring-boot:run`), a API fica disponível em `http://localhost:8080`.

### Movies — CRUD

**Listar todos os filmes**
```bash
curl -X GET http://localhost:8080/api/v1/movies
```

**Buscar filme por id**
```bash
curl -X GET http://localhost:8080/api/v1/movies/1
```

**Criar filme**
```bash
curl -i -X POST http://localhost:8080/api/v1/movies \
  -H "Content-Type: application/json" \
  -d '{
    "year": 2000,
    "title": "Battlefield Earth",
    "studios": "Warner Bros.",
    "producers": "Jonathan D. Krane, John Travolta",
    "winner": true
  }'
```
> O header `Location` da resposta traz a URL do recurso criado.

**Atualizar filme por completo (PUT)**
```bash
curl -X PUT http://localhost:8080/api/v1/movies/1 \
  -H "Content-Type: application/json" \
  -d '{
    "year": 2000,
    "title": "Battlefield Earth",
    "studios": "Warner Bros.",
    "producers": "Jonathan D. Krane, John Travolta",
    "winner": false
  }'
```

**Atualizar filme parcialmente (PATCH)**
```bash
curl -X PATCH http://localhost:8080/api/v1/movies/1 \
  -H "Content-Type: application/json" \
  -d '{
    "winner": true
  }'
```

**Remover filme**
```bash
curl -i -X DELETE http://localhost:8080/api/v1/movies/1
```

### Producers — Intervalo entre prêmios

```bash
curl -X GET http://localhost:8080/api/v1/movies/producers/award-intervals
```

Resposta esperada:
```json
{
  "min": [
    { "producer": "Joel Silver", "interval": 1, "previousWin": 1990, "followingWin": 1991 }
  ],
  "max": [
    { "producer": "Matthew Vaughn", "interval": 13, "previousWin": 2002, "followingWin": 2015 }
  ]
}
```

### Resumo dos endpoints

| Verbo  | Endpoint                                       | Descrição                              |
|--------|-------------------------------------------------|-----------------------------------------|
| GET    | `/api/v1/movies`                                | Lista todos os filmes                   |
| GET    | `/api/v1/movies/{id}`                           | Busca um filme por id                   |
| POST   | `/api/v1/movies`                                | Cria um novo filme                      |
| PUT    | `/api/v1/movies/{id}`                           | Substitui um filme por completo         |
| PATCH  | `/api/v1/movies/{id}`                           | Atualiza campos específicos de um filme |
| DELETE | `/api/v1/movies/{id}`                           | Remove um filme                         |
| GET    | `/api/v1/movies/producers/award-intervals`      | Produtor com maior e menor intervalo entre prêmios |