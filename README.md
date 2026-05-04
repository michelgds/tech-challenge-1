# 🧑‍💼 Tech Challenge — Sistema de Gestão de Usuários

API REST para gerenciamento de usuários desenvolvida com **Spring Boot 3**, **PostgreSQL** e **Docker**.

---

## 📋 Índice

- [Tecnologias](#-tecnologias)
- [Pré-requisitos](#-pré-requisitos)
- [Como executar](#-como-executar)
- [Variáveis de ambiente](#-variáveis-de-ambiente)
- [Endpoints](#-endpoints)
- [Tratamento de erros](#-tratamento-de-erros)
- [Estrutura do projeto](#-estrutura-do-projeto)
- [Documentação Swagger](#-documentação-swagger)

---

## 🚀 Tecnologias

| Tecnologia | Versão | Uso |
|---|---|---|
| Java | 17 | Linguagem |
| Spring Boot | 3.5.x | Framework principal |
| Spring JDBC (`JdbcClient`) | 6.x | Acesso ao banco de dados |
| Spring Validation | 3.x | Validação de DTOs |
| SpringDoc OpenAPI | 2.8.x | Documentação Swagger |
| PostgreSQL | 16 | Banco de dados relacional |
| Lombok | latest | Redução de boilerplate |
| Docker / Docker Compose | - | Containerização |

---

## 📦 Pré-requisitos

- [Java 17+](https://adoptium.net/)
- [Docker](https://www.docker.com/) >= 24.x
- [Docker Compose](https://docs.docker.com/compose/) >= 2.x
- [Maven](https://maven.apache.org/) (ou usar o `./mvnw` incluso no projeto)

---

## ▶️ Como executar

### Opção 1 — Docker Compose completo (recomendado)

Sobe o banco de dados **e** a aplicação juntos:

```bash
# Primeira execução (faz o build da imagem)
docker compose up --build

# Execuções seguintes
docker compose up
```

### Opção 2 — Apenas o banco via Docker + aplicação local

Ideal para desenvolvimento:

```bash
# Sobe apenas o PostgreSQL
docker compose up db

# Em outro terminal, sobe a aplicação
./mvnw spring-boot:run
```

> O `application.properties` já usa `localhost:5433` como padrão quando `DB_URL` não está definida.

### Comandos úteis

```bash
# Parar os containers
docker compose down

# Parar e remover volumes (limpa o banco)
docker compose down -v

# Ver logs da aplicação
docker compose logs -f app

# Ver logs do banco
docker compose logs -f db
```

---

## 🔧 Variáveis de ambiente

| Variável | Padrão (local) | Descrição |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5433/usuarios` | URL de conexão com o banco |
| `DB_USERNAME` | `tech-challenge` | Usuário do banco |
| `DB_PASSWORD` | `tech-challenge` | Senha do banco |

No ambiente Docker, essas variáveis são definidas automaticamente pelo `docker-compose.yml`.

---

## 📡 Endpoints

Base URL: `http://localhost:8080/v1/usuarios`

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/v1/usuarios` | Listar usuários com paginação |
| `GET` | `/v1/usuarios/{id}` | Buscar usuário por ID |
| `POST` | `/v1/usuarios` | Cadastrar novo usuário |
| `PUT` | `/v1/usuarios/{id}` | Atualizar dados do usuário (exceto senha) |
| `PATCH` | `/v1/usuarios/{id}/senha` | Trocar senha |
| `DELETE` | `/v1/usuarios/{id}` | Excluir usuário |
| `POST` | `/v1/usuarios/login` | Validar login e senha |

### Exemplos

#### Criar usuário
```bash
curl -X POST http://localhost:8080/v1/usuarios \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "João Silva",
    "email": "joao@email.com",
    "login": "joao123",
    "senha": "senha123",
    "tipo": "CLIENTE",
    "endereco": {
      "rua": "Rua das Flores",
      "numero": "123",
      "cidade": "São Paulo",
      "estado": "SP",
      "cep": "01310-100"
    }
  }'
```

#### Listar usuários (paginado)
```bash
curl "http://localhost:8080/v1/usuarios?page=1&size=10"
```

**Resposta:**
```json
[
  {
    "id": 1,
    "nome": "João Silva",
    "email": "joao@email.com",
    "login": "joao123",
    "tipo": "CLIENTE",
    "dataUltimaAlteracao": "2026-05-04T10:00:00",
    "endereco": {
      "rua": "Rua das Flores",
      "numero": "123",
      "cidade": "São Paulo",
      "estado": "SP",
      "cep": "01310-100"
    }
  }
]
```

#### Buscar por nome
```bash
curl "http://localhost:8080/v1/usuarios?nome=João"
```

#### Atualizar usuário
```bash
curl -X PUT http://localhost:8080/v1/usuarios/1 \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "João Silva Atualizado",
    "email": "joao.novo@email.com",
    "login": "joao123",
    "tipo": "CLIENTE",
    "endereco": {
      "rua": "Avenida Paulista",
      "numero": "1000",
      "cidade": "São Paulo",
      "estado": "SP",
      "cep": "01311-100"
    }
  }'
```

> ⚠️ **Nota:** Tentativas de enviar `"senha"` neste endpoint resultarão em erro 400.

#### Trocar senha
```bash
curl -X PATCH http://localhost:8080/v1/usuarios/1/senha \
  -H "Content-Type: application/json" \
  -d '{"senhaAtual": "senha123", "novaSenha": "novaSenha456"}'
```

#### Login
```bash
curl -X POST http://localhost:8080/v1/usuarios/login \
  -H "Content-Type: application/json" \
  -d '{"login": "joao123", "senha": "senha123"}'
```

---


Todos os erros seguem o padrão **RFC 7807 (ProblemDetail)**, nativo do Spring 6+:

```json
{
  "type": "about:blank",
  "title": "Recurso não encontrado",
  "status": 404,
  "detail": "Usuário não encontrado com id: 99"
}
```

### Mapeamento de erros

| Situação | Status HTTP | Título |
|---|---|---|
| Credenciais inválidas | `401` | Não autorizado |
| Recurso não encontrado | `404` | Recurso não encontrado |
| Regra de negócio violada (ex: e-mail duplicado, senha incorreta) | `422` | Erro de regra de negócio |
| Campos inválidos (`@Valid`) | `400` | Dados inválidos |
| Parâmetro de query ausente | `400` | Parâmetro ausente |
| Tipo de parâmetro inválido (ex: texto no lugar de número) | `400` | Tipo de parâmetro inválido |
| Conflito de dados | `409` | Conflito de dados |
| Erro inesperado | `500` | Erro interno do servidor |

---

## 🗂️ Estrutura do projeto

```
src/main/java/br/com/fiap/usuarios/
├── config/
│   └── OpenApiConfig.java                   # Configuração Swagger/OpenAPI
├── controllers/
│   ├── UsuarioController.java               # Endpoints /v1/usuarios
│   └── handlers/
│       └── ControllerExceptionHandler.java  # Tratamento global de erros (RFC 7807)
├── dtos/
│   ├── EnderecoDTO.java                     # DTO de endereço
│   ├── LoginRequestDTO.java                 # DTO de login
│   ├── SenhaUpdateDTO.java                  # DTO de troca de senha
│   ├── UsuarioRequestDTO.java               # DTO de criação de usuário
│   └── UsuarioUpdateDTO.java                # DTO de atualização (sem senha)
├── entities/
│   ├── Endereco.java                        # Objeto de valor: endereço
│   └── Usuario.java                         # Entidade principal
├── exceptions/
│   ├── AuthenticationException.java         # Credenciais inválidas (401)
│   ├── BusinessException.java               # Violação de regra de negócio (422)
│   └── ResourceNotFoundException.java       # Recurso não encontrado (404)
├── repositories/
│   ├── UsuarioRepository.java               # Interface do repositório
│   ├── UsuarioRepositoryImpl.java           # Implementação com JdbcClient
│   └── UsuarioRowMapper.java                # Mapeamento ResultSet → Usuario
└── services/
    └── UsuarioService.java                  # Lógica de negócio
```

---

## 📖 Documentação Swagger

Com a aplicação rodando, acesse:

| Recurso | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/api-docs |

---

## 🐳 Docker

### Containers

| Container | Imagem | Porta |
|---|---|---|
| `tech-challenge-app` | Build local (`Dockerfile`) | `8080` |
| `tech-challenge-db` | `postgres:16-alpine` | `5433` |

### Banco de dados

| Configuração | Valor |
|---|---|
| Nome do banco | `usuarios` |
| Usuário | `tech-challenge` |
| Senha | `tech-challenge` |
| Porta (host) | `5433` |

> O script `data.sql` é executado automaticamente na inicialização e popula o banco com dois usuários de exemplo (`admin` e `cliente`).
