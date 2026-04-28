# 📚 API de Gerenciamento de Livros

API REST desenvolvida com **Spring Boot 3**, responsável pelo gerenciamento de livros, incluindo operações de criação, atualização, exclusão e consulta (com e sem paginação).

---

## 🚀 Tecnologias utilizadas

- Java 21
- Spring Boot 3.5.x
- Spring Data JPA
- Hibernate
- H2 Database (ambiente de desenvolvimento)
- Bean Validation (Jakarta Validation)
- MapStruct
- Lombok
- OpenAPI / Swagger (springdoc)
- JUnit 5 + Mockito

---

## ▶️ Como executar o projeto

### Pré-requisitos
- Java 21
- Maven 3.9+

### Executando

```bash
mvn clean install
mvn spring-boot:run
```

Aplicação disponível em:

```
http://localhost:8080
```

---

## 📖 Documentação da API (Swagger)

Acesse a documentação interativa:

👉 http://localhost:8080/book-api/swagger-ui/index.html


---

## ⚠️ Tratamento de erros

A API possui um padrão único de resposta para erros.

### 🔴 400 - Erro de validação

```json
{
  "timestamp": "2026-04-28T12:00:00",
  "status": 400,
  "error": "BAD_REQUEST",
  "message": "Erro de validação nos campos",
  "path": "/v1/livro",
  "fieldErrors": [
    {
      "field": "titulo",
      "message": "O campo 'Título' deve ser informado."
    }
  ]
}
```

---

### 🟡 404 - Não encontrado

```json
{
  "status": 404,
  "error": "NOT_FOUND",
  "message": "Registro não encontrado",
  "path": "/v1/livro/1"
}
```

---

### 💣 500 - Erro interno

```json
{
  "status": 500,
  "error": "INTERNAL_SERVER_ERROR",
  "message": "Erro interno inesperado",
  "path": "/v1/livro"
}
```

---

## 🧪 Testes

Para executar os testes:

```bash
mvn test
```

---

## 🧠 Regras de negócio

- Não permite livros com o mesmo título
- Ano de publicação não pode ser maior que o ano atual
- Validação de campos obrigatórios

---

## ⚙️ Banco de dados (H2)

Console disponível em:

```
http://localhost:8080/book-api/h2-console
```

Configuração padrão:

```
JDBC URL: jdbc:h2:mem:testdb
User: sa
Password: (vazio)
```

![img.png](src/main/resources/img/banco_h2.png)