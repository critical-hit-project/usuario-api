# usuario-service

Cadastro de usuários do Critical Hit: login, carteira e jogos adquiridos.

Porta **8082** · Banco `critical_hit`, schema `usuario` · Consumido pela `loja-service`.

## Links

- Swagger UI: http://localhost:8082/swagger-ui/index.html
- OpenAPI: http://localhost:8082/v3/api-docs
- Health: http://localhost:8082/actuator/health

## Como executar

Pelo Docker, use o `docker-compose.yaml` da pasta `loja-api` (sobe postgres, jogo, usuario e loja):

```powershell
cd ..\loja-api
docker compose up -d --build
```

## Configuração

| Variável | Padrão |
|---|---|
| `SERVER_PORT` | `8082` |
| `DB_URL` | `jdbc:postgresql://localhost:5435/critical_hit?currentSchema=usuario` |
| `DB_USER` | `postgres` |
| `DB_PASSWORD` | `postgres` |

## Endpoints

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/usuarios` | Cadastrar |
| GET | `/usuarios?nome=` | Listar |
| GET | `/usuarios/{id}` | Buscar por id |
| PUT | `/usuarios/{id}` | Atualizar |
| DELETE | `/usuarios/{id}` | Excluir |
| POST | `/usuarios/login` | Login |
| POST | `/usuarios/{id}/carteira` | Depositar |
| POST | `/usuarios/{id}/compras` | Registrar compra |
| POST | `/usuarios/{id}/compras/efetivar` | Rota usada pela loja |
| GET | `/usuarios/{id}/jogos-adquiridos` | Listar jogos comprados |

## Dados padrão (migration V2)

O arquivo `V2__inserir_usuarios_padrao.sql` cria 2 usuários. A senha dos dois é `123456`.

| id | Nome | E-mail | Carteira |
|---|---|---|---|
| 1 | adm | adm@criticalhit.com | 500,00 |
| 2 | Ana Souza | ana@criticalhit.com | 50,00 |

A Ana tem saldo baixo para testar "saldo insuficiente".

Para recriar os dados do zero: `docker compose down -v` na pasta `loja-api`.
