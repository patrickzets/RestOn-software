# RestON

Sistema web para a gestão de um restaurante: mesas, reservas, comandas, cozinha e bar, caixa, cardápio, estoque e relatórios.

## Situação do projeto

O código está sendo enviado em partes, então o projeto ainda não está completo.

- **Backend:** os módulos principais já foram enviados. Enquanto o código é ajustado, a API pode não compilar.
- **Frontend:** por enquanto há a configuração do Angular e as telas em HTML e CSS, em `frontend/src/app/Web`. A aplicação Angular ainda não foi enviada.
- **Testes e documentação:** as pastas foram criadas, mas ainda estão vazias.

## Tecnologias

| Parte | Tecnologia |
|---|---|
| Backend | Java 21 e Spring Boot 4.1.2 (Maven), Spring Security, JPA/Hibernate e Flyway |
| Frontend | Angular 21 |
| Banco de dados | PostgreSQL 17 |
| Atualização em tempo real | Server-Sent Events (SSE) |

A lista completa de bibliotecas e versões está em [REQUISITOS.md](REQUISITOS.md).

## Perfis e permissões

Existem seis perfis: Administrador, Gerente, Garçom, Caixa, Cozinha e Bartender. As permissões são conferidas na API.

| Módulo | Quem usa |
|---|---|
| Mesas | Administrador, Gerente e Garçom. Algumas ações são só de Administrador e Gerente. |
| Reservas | Administrador, Gerente e Garçom |
| Comandas | Administrador, Gerente e Garçom. O Caixa pode consultar. |
| Pedidos | Administrador, Gerente, Garçom, Cozinha e Bartender. Cozinha e Bartender não lançam pedidos. |
| Caixa | Administrador, Gerente e Caixa. Algumas ações são só de Administrador e Gerente. |
| Cardápio | Administrador, Gerente, Garçom e Caixa consultam. Só Administrador e Gerente alteram. |
| Estoque, Equipe e Relatórios | Administrador e Gerente |
| Auditoria | Administrador |

## Como rodar o backend

### Programas necessários

- Java 21 (JDK)
- Docker Desktop, para o banco de dados
- Git

Não é preciso instalar o Maven. O projeto usa o Maven Wrapper (`mvnw`), que faz o download na primeira vez.

### 1. Banco de dados

Na pasta principal do projeto:

```bash
docker compose up -d
```

### 2. API

Na pasta `backend`:

```bash
./mvnw spring-boot:run
```

No Windows (PowerShell):

```powershell
.\mvnw.cmd spring-boot:run
```

A API usa o endereço http://localhost:8080 e a documentação fica em http://localhost:8080/swagger-ui.html. Na primeira execução, o Flyway cria as tabelas.

### Para desligar

Pare a API com `Ctrl+C`. Depois, na pasta principal:

```bash
docker compose stop
```

Os dados continuam salvos. O comando `docker compose down -v` apaga o banco inteiro.

## Primeiro acesso

Se o banco não tiver nenhum funcionário, a API cria o administrador. Quando nenhuma senha é informada, ela gera uma senha provisória e mostra no log uma única vez. A senha provisória precisa ser trocada no primeiro acesso.

## Configuração

Os valores padrão servem apenas para desenvolvimento. O arquivo `.env.example` mostra as variáveis disponíveis. O Docker Compose lê o arquivo `.env`; para a API, defina as variáveis no terminal ou na IDE.

| Variável | Para que serve |
|---|---|
| `RESTON_DB_NOME`, `RESTON_DB_USUARIO`, `RESTON_DB_SENHA` | Dados de acesso ao banco |
| `RESTON_DB_PORT` | Porta do banco |
| `RESTON_ADMIN_LOGIN`, `RESTON_ADMIN_SENHA` | Login e senha do primeiro administrador. A troca obrigatória só vale para a senha gerada pelo sistema |
| `RESTON_COOKIE_SEGURO` | Use `true` em produção, com HTTPS |
| `RESTON_UPLOAD_DIR` | Pasta das fotos do cardápio |
| `RESTON_DEMO_ATIVO` | Liga o modo de demonstração |

Nunca envie o arquivo `.env` nem senhas reais para o GitHub.

## Modo de demonstração

Preenche um banco vazio com dados de exemplo, como funcionários, mesas, cardápio, estoque, reservas e vendas. Use apenas em desenvolvimento.

No PowerShell, dentro da pasta `backend`:

```powershell
$env:RESTON_DEMO_ATIVO="true"
.\mvnw.cmd spring-boot:run
```

A senha dos usuários de demonstração aparece no log da API.

## Estrutura

```
backend/
  src/main/java/br/edu/reston/    código da API, separado por módulo
  src/main/resources/             configurações, migrações do banco e fotos de demonstração
  src/test/                       testes (ainda sem arquivos)
frontend/
  src/app/Web/                    telas em HTML e CSS
  src/app/paginas/                telas do Angular (ainda sem arquivos)
docs/                             documentação (ainda sem arquivos)
docker-compose.yml                banco de dados de desenvolvimento
.env.example                      exemplo de variáveis de ambiente
```

## Créditos

As fotos do cardápio de demonstração têm autor e licença informados em [CREDITOS.md](backend/src/main/resources/demo/fotos/CREDITOS.md). Mantenha os créditos ao reutilizar as fotos.
