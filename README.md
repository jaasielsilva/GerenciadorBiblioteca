# 📚 Sistema de Gerenciamento de Biblioteca

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.14-brightgreen?style=for-the-badge&logo=springboot)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3.x-005F0F?style=for-the-badge&logo=thymeleaf)
![MySQL](https://img.shields.io/badge/MySQL-8.x-4479A1?style=for-the-badge&logo=mysql)
![Lombok](https://img.shields.io/badge/Lombok-v1.18-red?style=for-the-badge)
![Hibernate](https://img.shields.io/badge/JPA%20/%20Hibernate-Active-blue?style=for-the-badge&logo=hibernate)

Este projeto é um **Sistema de Gerenciamento de Biblioteca** robusto e completo, desenvolvido em **Spring Boot 3** com suporte a **Java 17**. A aplicação possui uma arquitetura híbrida inteligente: oferece uma interface web visual rica baseada em **Thymeleaf & HTML5** para o usuário final, e em paralelo expõe uma **API RESTful** completa com respostas padronizadas em formato JSON.

---

## 🏛️ Arquitetura e Estrutura do Projeto

A aplicação segue o padrão de arquitetura em camadas do ecossistema Spring:

*   **`model/entity`**: Contém as entidades JPA que mapeiam as tabelas do banco de dados relacional (`Autor`, `Livro` e `Emprestimo`).
*   **`model/dto`**: Objetos de Transferência de Dados (DTOs) que desacoplam a camada de apresentação das entidades do banco de dados, garantindo validação de entrada refinada.
*   **`repository`**: Interfaces que estendem `JpaRepository`, fornecendo acesso facilitado ao banco de dados MySQL e consultas customizadas.
*   **`service`**: Camada que centraliza todas as **Regras de Negócio (RN)**, validações lógicas e controle transacional.
*   **`controller/api`**: Controladores REST que lidam com as requisições HTTP da API JSON.
*   **`controller/web`**: Controladores de visualização Thymeleaf que realizam o mapeamento e renderização das telas HTML.
*   **`exception` & `exception/handler`**: Estrutura robusta de tratamento global de exceções, interceptando erros e devolvendo payloads padronizados.

### 📁 Estrutura de Pastas

```text
biblioteca/
├── src/main/java/com/exemplo/biblioteca/
│   ├── BibliotecaApplication.java        # Classe Principal de Inicialização
│   ├── config/                           # Arquivos de Configuração
│   ├── controller/
│   │   ├── api/                          # Controladores REST API (JSON)
│   │   └── web/                          # Controladores Web (Thymeleaf MVC)
│   ├── exception/
│   │   ├── BusinessException.java        # Exceção para regras de negócio (409 Conflict)
│   │   ├── ResourceNotFoundException.java# Exceção para recurso não encontrado (404)
│   │   └── handler/                      # Manipuladores globais e respostas de erro
│   ├── model/
│   │   ├── dto/                          # DTOs de Entrada (Request) e Saída (Response)
│   │   └── entity/                       # Entidades JPA (Mapeamento de Tabelas)
│   ├── repository/                       # Camada de Acesso a Dados (Spring Data JPA)
│   └── service/                          # Camada de Lógica de Negócios e Transações
├── src/main/resources/
│   ├── application.properties            # Configurações básicas auxiliares
│   ├── static/                           # Recursos Estáticos (CSS, JS, Imagens)
│   └── templates/                        # Telas HTML Thymeleaf (Web UI)
├── application.yml                       # Configurações de Banco de Dados e JPA
└── pom.xml                               # Gerenciador de Dependências Maven
```

---

## ⚙️ Configuração e Banco de Dados

A aplicação está configurada para conectar-se a um banco de dados **MySQL** local chamado `biblioteca_db`. A criação automática da base de dados e a atualização do esquema das tabelas estão configuradas por padrão.

No arquivo [`application.yml`](file:///c:/Users/Dell/Documents/projetos/Exercicios/biblioteca/application.yml):

```yaml
spring:
  application:
    name: biblioteca-api
  
  datasource:
    url: jdbc:mysql://localhost:3306/biblioteca_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=America/Sao_Paulo&allowPublicKeyRetrieval=true
    username: root
    password: 12345
    driver-class-name: com.mysql.cj.jdbc.Driver
  
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQLDialect
        format_sql: true

server:
  error:
    include-message: always
    include-binding-errors: always
```

---

## 📑 Manual Completo da API REST

A API expõe três recursos principais: **Autores**, **Livros** e **Empréstimos**. Abaixo estão detalhadas todas as rotas com seus respectivos comportamentos em caso de **Sucesso** e **Erro**.

---

### 1. Autores (`/api/autores`)

#### **[POST] Cadastrar Autor**
Cadastra um novo autor na base de dados.

##### **Cenário 1: Cadastro com Sucesso (HTTP 201 Created)**
*   **Requisição:**
    *   **URL:** `POST http://localhost:8080/api/autores`
    *   **Headers:** `Content-Type: application/json`
    *   **Body (JSON):**
        ```json
        {
          "nome": "Machado de Assis",
          "nacionalidade": "Brasileira",
          "dataNascimento": "1839-06-21"
        }
        ```
*   **Resposta:**
    *   **Status:** `201 Created`
    *   **Body (JSON):**
        ```json
        {
          "id": 1,
          "nome": "Machado de Assis",
          "nacionalidade": "Brasileira",
          "dataNascimento": "1839-06-21"
        }
        ```

##### **Cenário 2: Erro de Validação de Entrada - Nome Vazio ou Data no Futuro (HTTP 400 Bad Request)**
Se o nome for deixado em branco, ou a data de nascimento for no futuro, a API retorna as inconsistências em uma estrutura amigável.
*   **Requisição:**
    *   **Body (JSON) Inválido:**
        ```json
        {
          "nome": "",
          "nacionalidade": "Brasileira",
          "dataNascimento": "2050-01-01"
        }
        ```
*   **Resposta:**
    *   **Status:** `400 Bad Request`
    *   **Body (JSON):**
        ```json
        {
          "timestamp": "2026-05-24T12:00:15.123456",
          "status": 400,
          "error": "Validation Error",
          "message": "Campos inválidos",
          "fieldErrors": {
            "nome": "Nome é obrigatório",
            "dataNascimento": "Data de nascimento deve ser no passado"
          }
        }
        ```

---

#### **[GET] Listar Todos os Autores**
Busca todos os autores cadastrados.
*   **Requisição:** `GET http://localhost:8080/api/autores`
*   **Resposta (HTTP 200 OK):**
    ```json
    [
      {
        "id": 1,
        "nome": "Machado de Assis",
        "nacionalidade": "Brasileira",
        "dataNascimento": "1839-06-21"
      }
    ]
    ```

---

#### **[GET] Buscar Autor por ID**
Busca os detalhes de um autor específico informando seu ID.

##### **Cenário 1: Sucesso (HTTP 200 OK)**
*   **Requisição:** `GET http://localhost:8080/api/autores/1`
*   **Resposta:**
    ```json
    {
      "id": 1,
      "nome": "Machado de Assis",
      "nacionalidade": "Brasileira",
      "dataNascimento": "1839-06-21"
    }
    ```

##### **Cenário 2: Autor Não Encontrado (HTTP 404 Not Found)**
Se o ID solicitado não existir no banco.
*   **Requisição:** `GET http://localhost:8080/api/autores/999`
*   **Resposta:**
    *   **Status:** `404 Not Found`
    *   **Body (JSON):**
        ```json
        {
          "timestamp": "2026-05-24T12:05:40.987654",
          "status": 404,
          "error": "Not Found",
          "message": "Autor não encontrado com id: 999"
        }
        ```

---

### 2. Livros (`/api/livros`)

#### **[POST] Cadastrar Livro**
Cadastra um novo livro e vincula-o a um autor existente.

##### **Cenário 1: Cadastro com Sucesso (HTTP 201 Created)**
*   **Requisição:**
    *   **URL:** `POST http://localhost:8080/api/livros`
    *   **Body (JSON):**
        ```json
        {
          "titulo": "Dom Casmurro",
          "isbn": "978-85-359-0277-2",
          "anoPublicacao": 1899,
          "autorId": 1
        }
        ```
*   **Resposta:**
    *   **Status:** `201 Created`
    *   **Body (JSON):**
        ```json
        {
          "id": 1,
          "titulo": "Dom Casmurro",
          "isbn": "978-85-359-0277-2",
          "anoPublicacao": 1899,
          "disponivel": true,
          "autor": {
            "id": 1,
            "nome": "Machado de Assis"
          }
        }
        ```

##### **Cenário 2: Autor Não Existente (HTTP 404 Not Found)**
Se tentar cadastrar um livro para um autor que não existe no banco de dados.
*   **Requisição:**
    *   **Body (JSON):**
        ```json
        {
          "titulo": "Dom Casmurro",
          "isbn": "978-85-359-0277-2",
          "anoPublicacao": 1899,
          "autorId": 999
        }
        ```
*   **Resposta:**
    *   **Status:** `404 Not Found`
    *   **Body (JSON):**
        ```json
        {
          "timestamp": "2026-05-24T12:10:05",
          "status": 404,
          "error": "Not Found",
          "message": "Autor não encontrado com id: 999"
        }
        ```

##### **Cenário 3: ISBN Duplicado (HTTP 409 Conflict)**
O ISBN de cada livro deve ser único. Se o ISBN informado já estiver registrado, o sistema bloqueia o cadastro.
*   **Requisição:**
    *   **Body (JSON) [ISBN já cadastrado anteriormente]:**
        ```json
        {
          "titulo": "Outra Edição Dom Casmurro",
          "isbn": "978-85-359-0277-2",
          "anoPublicacao": 2010,
          "autorId": 1
        }
        ```
*   **Resposta:**
    *   **Status:** `409 Conflict`
    *   **Body (JSON):**
        ```json
        {
          "timestamp": "2026-05-24T12:12:30",
          "status": 409,
          "error": "Conflict",
          "message": "ISBN já cadastrado: 978-85-359-0277-2"
        }
        ```

##### **Cenário 4: Erro de Validação de Formato do ISBN (HTTP 400 Bad Request)**
O ISBN deve seguir obrigatoriamente a expressão regular `^978-[0-9\-]+$` (iniciando com prefixo 978).
*   **Requisição:**
    *   **Body (JSON) [ISBN fora do padrão]:**
        ```json
        {
          "titulo": "Dom Casmurro",
          "isbn": "85-359-0277-2",
          "anoPublicacao": 1899,
          "autorId": 1
        }
        ```
*   **Resposta:**
    *   **Status:** `400 Bad Request`
    *   **Body (JSON):**
        ```json
        {
          "timestamp": "2026-05-24T12:13:00",
          "status": 400,
          "error": "Validation Error",
          "message": "Campos inválidos",
          "fieldErrors": {
            "isbn": "ISBN deve estar no formato 978-..."
          }
        }
        ```

---

#### **[GET] Listar Livros (Com Filtro Opcional)**
Lista todos os livros. É possível filtrar opcionalmente por `autorId`.
*   **Requisição (Sem Filtro):** `GET http://localhost:8080/api/livros`
*   **Requisição (Com Filtro):** `GET http://localhost:8080/api/livros?autorId=1`
*   **Resposta (HTTP 200 OK):**
    ```json
    [
      {
        "id": 1,
        "titulo": "Dom Casmurro",
        "isbn": "978-85-359-0277-2",
        "anoPublicacao": 1899,
        "disponivel": true,
        "autor": {
          "id": 1,
          "nome": "Machado de Assis"
        }
      }
    ]
    ```

---

#### **[PUT] Atualizar Livro**
Atualiza as informações de um livro.

##### **Cenário Único de Erro Especial (HTTP 409 Conflict)**
Se você alterar o ISBN para um valor pertencente a outro livro diferente, o sistema irá barrar a atualização.
*   **Requisição:** `PUT http://localhost:8080/api/livros/1`
*   **Resposta de Conflito:**
    ```json
    {
      "timestamp": "2026-05-24T12:15:00",
      "status": 409,
      "error": "Conflict",
      "message": "ISBN já cadastrado: [ISBN de outro livro]"
    }
    ```

---

#### **[DELETE] Deletar Livro**
Remove o livro correspondente ao ID informado.

##### **Cenário de Bloqueio por Dependência (HTTP 409 Conflict)**
Pelas regras de integridade do negócio, um livro que possui histórico de empréstimo não pode ser apagado do banco de dados.
*   **Requisição:** `DELETE http://localhost:8080/api/livros/1`
*   **Resposta:**
    *   **Status:** `409 Conflict`
    *   **Body (JSON):**
        ```json
        {
          "timestamp": "2026-05-24T12:16:55",
          "status": 409,
          "error": "Conflict",
          "message": "Livro possui empréstimos associados"
        }
        ```

---

### 3. Empréstimos (`/api/emprestimos`)

#### **[POST] Realizar Empréstimo**
Registra o empréstimo de um livro para um determinado cliente.

##### **Cenário 1: Empréstimo realizado com Sucesso (HTTP 201 Created)**
Ao realizar o empréstimo com sucesso, o status do livro (`disponivel`) é automaticamente atualizado para `false` no banco de dados.
*   **Requisição:**
    *   **URL:** `POST http://localhost:8080/api/emprestimos`
    *   **Body (JSON):**
        ```json
        {
          "livroId": 1,
          "nomeCliente": "Felipe Souza"
        }
        ```
*   **Resposta:**
    *   **Status:** `201 Created`
    *   **Body (JSON):**
        ```json
        {
          "id": 1,
          "livro": {
            "id": 1,
            "titulo": "Dom Casmurro",
            "isbn": "978-85-359-0277-2"
          },
          "nomeCliente": "Felipe Souza",
          "dataEmprestimo": "2026-05-24",
          "dataDevolucao": null,
          "devolvido": false,
          "status": "EMPRESTADO"
        }
        ```

##### **Cenário 2: Livro Já Alugado / Indisponível (HTTP 409 Conflict)**
Se o livro solicitado já estiver alugado por outro cliente (ou seja, `disponivel = false`), a transação é cancelada.
*   **Requisição:**
    *   **Body (JSON) [Tentativa de alugar livro indisponível]:**
        ```json
        {
          "livroId": 1,
          "nomeCliente": "Amanda Lima"
        }
        ```
*   **Resposta:**
    *   **Status:** `409 Conflict`
    *   **Body (JSON):**
        ```json
        {
          "timestamp": "2026-05-24T12:20:00",
          "status": 409,
          "error": "Conflict",
          "message": "Livro não está disponível para empréstimo"
        }
        ```

---

#### **[PUT] Registrar Devolução**
Registra o retorno do livro à biblioteca.

##### **Cenário 1: Devolução com Sucesso (HTTP 200 OK)**
Define a `dataDevolucao` como a data atual, altera `devolvido` para `true` e marca o respectivo livro como `disponivel = true`.
*   **Requisição:**
    *   **URL:** `PUT http://localhost:8080/api/emprestimos/1/devolucao`
*   **Resposta:**
    *   **Status:** `200 OK`
    *   **Body (JSON):**
        ```json
        {
          "id": 1,
          "livro": {
            "id": 1,
            "titulo": "Dom Casmurro",
            "isbn": "978-85-359-0277-2"
          },
          "nomeCliente": "Felipe Souza",
          "dataEmprestimo": "2026-05-24",
          "dataDevolucao": "2026-05-24",
          "devolvido": true,
          "status": "DEVOLVIDO"
        }
        ```

##### **Cenário 2: Empréstimo Já Devolvido Anteriormente (HTTP 409 Conflict)**
Não é permitido registrar uma devolução em um empréstimo já finalizado.
*   **Requisição:** `PUT http://localhost:8080/api/emprestimos/1/devolucao`
*   **Resposta:**
    *   **Status:** `409 Conflict`
    *   **Body (JSON):**
        ```json
        {
          "timestamp": "2026-05-24T12:22:15",
          "status": 409,
          "error": "Conflict",
          "message": "Empréstimo já foi devolvido"
        }
        ```

---

#### **[GET] Listar Empréstimos (Filtro por Status)**
Lista todos os registros de empréstimos, permitindo filtrar pelo status de devolução.
*   **Filtros:**
    *   `GET http://localhost:8080/api/emprestimos?devolvido=true` (Retorna apenas os finalizados)
    *   `GET http://localhost:8080/api/emprestimos?devolvido=false` (Retorna apenas os ativos)
    *   `GET http://localhost:8080/api/emprestimos` (Retorna todos)

---

## 🛡️ Tabela de Tratamento de Exceções Globais

Todas as respostas de erro da API são estruturadas sob os objetos `ErrorResponse` ou `ValidationErrorResponse` de acordo com a tabela abaixo:

| Exceção Interceptada | Status HTTP | Categoria | Finalidade / Origem do Erro |
| :--- | :---: | :--- | :--- |
| `MethodArgumentNotValidException` | `400 Bad Request` | Validation Error | Campos obrigatórios ausentes, tamanho inadequado, padrão ISBN incorreto ou data de nascimento inválida. Retorna o mapa detalhado dos campos no objeto `fieldErrors`. |
| `ResourceNotFoundException` | `404 Not Found` | Not Found | Busca de IDs inexistentes para Autores, Livros ou Empréstimos no banco de dados. |
| `BusinessException` | `409 Conflict` | Conflict | Quebra de regras de negócio (Livro indisponível, ISBN duplicado, tentar deletar livro alugado/associado ou devolução dupla). |
| `Exception` (Genérica) | `500 Server Error` | Internal Server Error | Qualquer falha crítica inesperada do servidor. Esconde detalhes internos e mostra mensagem segura ao cliente. |

---

## 💻 Interface Web Visual (Thymeleaf UI)

Para além da API REST, a aplicação expõe um **Portal Web Amigável** em HTML5 puro estilizado de forma organizada.

### Rotas do Portal Web

*   **Página Inicial (Home)**: `/`
    *   Contém um menu de acesso rápido para as seções de Autores, Livros e Empréstimos.
*   **Módulo de Autores**:
    *   `/autores` (Lista todos os autores cadastrados e oferece visualização de detalhes)
    *   `/autores/novo` (Formulário completo de inserção de autor com exibição de erros de validação na tela)
    *   `/autores/{id}` (Tela de detalhes e datas formatadas)
*   **Módulo de Livros**:
    *   `/livros` (Listagem geral e filtrada dos livros)
    *   `/livros/novo` (Formulário de cadastro com campo dinâmico `<select>` carregando a lista de autores do sistema)
    *   `/livros/{id}` (Detalhes completos do livro)
    *   `/livros/{id}/editar` (Formulário de edição pré-preenchido carregando dados da entidade)
    *   `/livros/{id}/deletar` (Ação direta para exclusão do livro respeitando regras de negócios)
*   **Módulo de Empréstimos**:
    *   `/emprestimos` (Lista todos os empréstimos ativos e concluídos)
    *   `/emprestimos/novo` (Formulário de registro de empréstimo)
    *   `/emprestimos/{id}/devolucao` (Botão de ação rápida que executa a devolução do livro e redireciona de volta à listagem com alertas de confirmação)

---

## 🚀 Como Executar a Aplicação

### Pré-requisitos
*   **Java 17** SDK instalado
*   **MySQL Server 8.x** em execução
*   **Maven 3.x** configurado (ou use o empacotador `./mvnw` incluso)

### Passos para Execução
1.  **Configure o Banco de Dados:**
    *   Certifique-se de que o servidor MySQL está rodando na porta `3306`.
    *   Certifique-se de que o usuário no banco é `root` com a senha `12345` (ou altere estes valores no arquivo `application.yml` antes do início).
2.  **Inicie a Aplicação:**
    *   Abra o seu terminal na pasta raiz do projeto.
    *   Proponha a execução do comando do Maven:
        ```bash
        ./mvnw spring-boot:run
        ```
    *   *(Em sistemas Windows, use `mvnw.cmd spring-boot:run` ou `mvn spring-boot:run` se tiver o Maven global)*.
3.  **Acesse no Navegador:**
    *   **Portal Web (Thymeleaf UI):** Abra o seu navegador de preferência e acesse o endereço [http://localhost:8080](http://localhost:8080).
    *   **Acesso à API REST:** Utilize clientes de requisições HTTP (como Postman, Insomnia, ou a extensão Thunder Client do VS Code) apontando para as rotas em `http://localhost:8080/api/...`.

---

## 👥 Autor

*   **Desenvolvedor do Projeto:** *Exercício de Biblioteca Integrado*
*   **Objetivo:** Exercício de aplicação prática de conceitos avançados de Spring Boot, DTOs, JPA Hibernate, Regras de Negócio e Tratamento Centralizado de Exceções.
