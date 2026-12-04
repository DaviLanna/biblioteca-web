# Biblioteca Web

Sistema web para cadastro de **Autores** e **Livros** (CRUD completo dos dois).
Cada livro é escrito por **um** autor e um autor pode ter **vários** livros: relacionamento **1 : N**
(mesma ideia de *Contato (1) → Compromisso (N)* do projeto Agenda Web).

Trabalho em dupla – Engenharia de Software – Parte 2 (Laboratório).

## Tecnologias

| Camada | Tecnologia |
|---|---|
| Backend | Java 17 + Spring Boot 3.2 (Web, Data JPA, Validation, Lombok) + Maven |
| Frontend | React 18 + React Router 6 + Axios (react-scripts 5) • Node.js 20 + npm |
| Banco de dados | PostgreSQL 15 (desenvolvimento) • H2 em memória (perfil `test`) |
| Testes | JUnit 5 + Mockito (`@WebMvcTest`, `@MockBean`, MockMvc) • `@SpringBootTest` • Jest • JaCoCo |
| Versão / CI / Containers | Git + GitHub • GitHub Actions • Docker + Docker Compose |

## Modelo de dados

```mermaid
erDiagram
    AUTORES ||--o{ LIVROS : escreve
    AUTORES {
        bigint id PK
        varchar(100) nome
        varchar(50) nacionalidade
        date data_nascimento
        timestamp criado_em
    }
    LIVROS {
        bigint id PK
        varchar(200) titulo
        varchar(20) isbn
        integer ano_publicacao
        varchar(50) genero
        bigint autor_id FK
        timestamp criado_em
    }
```

A chave estrangeira `autor_id` fica na tabela `livros` (lado N). No código, o relacionamento fica só em
`Livro.java` (`@ManyToOne` + `@JoinColumn(name = "autor_id")`); `Autor` **não** tem `List<Livro>`, para o
JSON não entrar em loop.

## Estrutura de pastas

```
biblioteca-web/
├── backend/
│   ├── pom.xml e Dockerfile
│   └── src/
│       ├── main/java/com/biblioteca/
│       │   ├── BibliotecaApplication.java
│       │   ├── model/        Autor.java, Livro.java
│       │   ├── repository/   AutorRepository.java, LivroRepository.java
│       │   └── controller/   AutorController.java, LivroController.java
│       ├── main/resources/application.properties        (PostgreSQL biblioteca_db)
│       └── test/
│           ├── java/com/biblioteca/controller/          AutorControllerTest, LivroControllerTest
│           ├── java/com/biblioteca/IntegracaoTest.java
│           └── resources/application-test.properties    (H2 em memória)
├── frontend/
│   ├── package.json, Dockerfile, nginx.conf, public/
│   └── src/
│       ├── App.js, App.css, index.js
│       ├── services/api.js                              (autorService, livroService)
│       └── components/  AutorList.js, AutorForm.js, LivroList.js, LivroForm.js
├── docker-compose.yml
├── .github/workflows/ci-cd.yml
└── README.md
```

## API REST

| Verbo | URL | O que faz | Status |
|---|---|---|---|
| POST | `/api/autores` | Cria um autor | 201 (400 se inválido) |
| GET | `/api/autores` | Lista todos (ordem: nome) | 200 |
| GET | `/api/autores/{id}` | Busca um autor | 200 / 404 |
| PUT | `/api/autores/{id}` | Atualiza um autor | 200 / 404 |
| DELETE | `/api/autores/{id}` | Remove um autor | 200 / 404 (409 se tiver livros) |
| POST | `/api/livros` | Cria um livro ligado a um autor | 201 (400 se autor não existe) |
| GET | `/api/livros` | Lista todos (ordem: título) | 200 |
| GET | `/api/livros/{id}` | Busca um livro | 200 / 404 |
| PUT | `/api/livros/{id}` | Atualiza um livro (inclusive o autor) | 200 / 404 |
| DELETE | `/api/livros/{id}` | Remove um livro | 200 / 404 |
| GET | `/api/livros/autor/{autorId}` | Lista os livros de um autor | 200 |

Para vincular um livro a um autor, o JSON leva só o id do autor:

```json
{ "titulo": "Dom Casmurro", "isbn": "978-8535910667", "anoPublicacao": 1899,
  "genero": "Romance", "autor": { "id": 1 } }
```

Datas no formato `AAAA-MM-DD` (ex.: `1839-06-21`). Swagger: <http://localhost:8080/swagger-ui.html>.

## Como executar

### Tudo com Docker (recomendado)

```bash
docker-compose up -d --build      # ou: docker compose up -d --build
```

| Serviço | Endereço |
|---|---|
| Frontend (React + Nginx) | <http://localhost:3000> |
| Backend (API) | <http://localhost:8080/api/autores> |
| PostgreSQL 15 | `localhost:5432` – banco `biblioteca_db`, usuário/senha `postgres`/`postgres` |

Para parar: `docker-compose down` (acrescente `-v` para apagar os dados do banco).

### Desenvolvimento local

```bash
# 1) só o banco
docker-compose up -d postgres

# 2) backend (porta 8080)
cd backend
mvn spring-boot:run

# 3) frontend (porta 3000), em outro terminal
cd frontend
npm install
npm start
```

### Testes de aceitação com curl

```bash
curl -X POST http://localhost:8080/api/autores -H "Content-Type: application/json" \
  -d '{"nome":"Machado de Assis","nacionalidade":"Brasileira","dataNascimento":"1839-06-21"}'

curl -X POST http://localhost:8080/api/livros -H "Content-Type: application/json" \
  -d '{"titulo":"Dom Casmurro","isbn":"978-8535910667","anoPublicacao":1899,"genero":"Romance","autor":{"id":1}}'

curl http://localhost:8080/api/livros
```

## Como rodar os testes

```bash
cd backend
mvn test -Dtest="*ControllerTest"   # unitários (JUnit 5 + Mockito, MockMvc)
mvn test -Dtest="IntegracaoTest"    # integração (@SpringBootTest + H2)
mvn test                            # todos + relatório JaCoCo em target/site/jacoco/index.html

cd ../frontend
npm test -- --watchAll=false        # Jest
npm run build
```

Os testes do backend não precisam de PostgreSQL: o perfil `test` usa H2 em memória.

## CI (GitHub Actions)

`.github/workflows/ci-cd.yml` roda em todo `push` e `pull_request` na `main`:

1. **test-backend** – Java 17, `mvn test` (unitários + integração + JaCoCo).
2. **test-frontend** – Node 20, `npm ci`, `npm test`, `npm run build`.
3. **deploy** (extra) – `docker compose build`, sobe os 3 containers e faz os testes de aceitação com `curl`
   (cria um autor e um livro vinculado). O deploy na AWS não é feito: precisa de conta e credenciais.

## Fluxo de trabalho (Git)

1. `main` com a estrutura inicial → cada integrante cria sua branch (`feature/autores`, `feature/livros`).
2. Commits pequenos (`feat: Autor entity + repository`, `feat: AutorController (CRUD)`, `test: AutorControllerTest`, ...).
3. `git push origin feature/...` → Pull Request para a `main` → o colega revisa (Code Review) → merge.
4. `git pull origin main` e resolução de conflitos em `api.js` e `App.js`.

## Divisão de trabalho da dupla

| Integrante | Responsabilidade | Branch |
|---|---|---|
| Aluno(a) 1 – DEV 1 | CRUD de **Autores**: `Autor.java`, `AutorRepository`, `AutorController`, `AutorControllerTest`, `AutorList.js`, `AutorForm.js` • Dockerfiles, `nginx.conf`, `docker-compose.yml` | `feature/autores` |
| Aluno(a) 2 – DEV 2 | CRUD de **Livros**: `Livro.java`, `LivroRepository`, `LivroController`, `LivroControllerTest`, `LivroList.js`, `LivroForm.js` • `IntegracaoTest`, CI (`ci-cd.yml`), README | `feature/livros` |

Arquivos comuns (`api.js`, `App.js`) foram editados pelos dois e os conflitos resolvidos no merge.
Cada um revisou o Pull Request do outro.
