# Categoriza Cartão API

API REST para gestão de propostas de cartão de crédito com validação de elegibilidade e ativação de benefícios.

## Tecnologias

- Java 21
- Spring Boot 3.3.5
- Spring Data JPA
- H2 (banco em memória)
- Bean Validation
- SpringDoc OpenAPI (Swagger)
- Lombok
- JUnit 5 + Mockito

## Arquitetura

O projeto segue os princípios da **Clean Architecture**, com separação clara entre camadas e inversão de dependência:

```
com.categorizacartao/
├── domain/          # Entidades, enums, exceções e regras de negócio puras
├── application/     # Casos de uso e contratos (ports in/out)
├── adapter/         # Entrada web (controller + DTOs) e saída (JPA)
└── infrastructure/  # Configurações e tratamento global de erros
```

A camada `domain` não conhece nenhuma outra camada. Os casos de uso em `application` definem interfaces (`*RepositoryPort`) que os repositórios JPA em `adapter/out` implementam diretamente — sem classes adaptadoras intermediárias.

## Regras de Negócio

### Ofertas

| Oferta | Critérios |
|--------|-----------|
| **A** | Renda acima de R$ 1.000 |
| **B** | Renda acima de R$ 15.000 **e** investimentos acima de R$ 5.000 |
| **C** | Renda acima de R$ 50.000 **e** conta corrente há mais de 2 anos |

### Benefícios

| Benefício | Disponibilidade |
|-----------|----------------|
| **CASHBACK** | Todas as ofertas — exclusivo com PONTOS |
| **PONTOS** | Todas as ofertas — exclusivo com CASHBACK |
| **SALA_VIP** | Apenas Ofertas B e C |
| **SEGURO_VIAGEM** | Apenas Oferta C |

> Benefícios solicitados que não sejam elegíveis para a oferta escolhida são removidos automaticamente (a proposta não é rejeitada por isso).

## Executando o projeto

### Com Docker (recomendado)

**Pré-requisito:** Docker e Docker Compose instalados.

```bash
# Clonar o repositório
git clone https://github.com/Sampaio-Thiago/categorizaCartao.git
cd categorizaCartao

# Build e subir
docker compose up --build

# Rodar em background
docker compose up --build -d

# Parar
docker compose down
```

### Sem Docker

**Pré-requisito:** Java 21 e Maven instalados.

```bash
git clone https://github.com/Sampaio-Thiago/categorizaCartao.git
cd categorizaCartao
mvn spring-boot:run
```

A aplicação sobe em `http://localhost:8080`.

## Endpoints

| Método | URL | Descrição |
|--------|-----|-----------|
| `POST` | `/propostas` | Submete uma proposta de cartão |
| `GET` | `/propostas/{id}` | Consulta o status de uma proposta |

### Exemplo — Proposta aprovada (Oferta B)

```bash
curl -X POST http://localhost:8080/propostas \
  -H "Content-Type: application/json" \
  -d '{
    "nomeCliente": "Carlos Mendes",
    "cpf": "222.333.444-55",
    "renda": 20000.00,
    "investimentos": 8000.00,
    "tipoOferta": "B",
    "beneficiosSolicitados": ["CASHBACK", "SALA_VIP"]
  }'
```

### Exemplo — Proposta aprovada (Oferta C)

```bash
curl -X POST http://localhost:8080/propostas \
  -H "Content-Type: application/json" \
  -d '{
    "nomeCliente": "Ana Paula Ferreira",
    "cpf": "333.444.555-66",
    "renda": 60000.00,
    "investimentos": 15000.00,
    "tempoContaCorrenteAnos": 5,
    "tipoOferta": "C",
    "beneficiosSolicitados": ["PONTOS", "SALA_VIP", "SEGURO_VIAGEM"]
  }'
```

### Exemplo de resposta (aprovada)

```json
{
  "id": 1,
  "nomeCliente": "Carlos Mendes",
  "cpfMascarado": "***.***.***-**",
  "tipoOferta": "B",
  "status": "APROVADA",
  "motivoRejeicao": null,
  "numeroCartao": "1234-5678-9012-3456",
  "beneficiosAtivados": ["CASHBACK", "SALA_VIP"],
  "historico": [
    { "descricao": "Proposta recebida para Oferta B", "timestamp": "..." },
    { "descricao": "Elegibilidade para Oferta B confirmada", "timestamp": "..." },
    { "descricao": "Conta cartão criada: ****-****-****-3456", "timestamp": "..." },
    { "descricao": "Benefício ativado: CASHBACK", "timestamp": "..." },
    { "descricao": "Benefício ativado: SALA_VIP", "timestamp": "..." },
    { "descricao": "Proposta aprovada com sucesso", "timestamp": "..." }
  ],
  "dataCriacao": "..."
}
```

### Exemplo de resposta (rejeitada)

```json
{
  "id": 2,
  "nomeCliente": "Pedro Costa",
  "cpfMascarado": "***.***.***-**",
  "tipoOferta": "B",
  "status": "REJEITADA",
  "motivoRejeicao": "Critérios não atendidos para Oferta B (exigido: renda acima de R$ 15.000,00 e investimentos acima de R$ 5.000,00)",
  "numeroCartao": null,
  "beneficiosAtivados": [],
  "historico": [...],
  "dataCriacao": "..."
}
```

## Documentação interativa

Com a aplicação rodando:

| Interface | URL |
|-----------|-----|
| **Swagger UI** | http://localhost:8080/swagger-ui.html |
| **OpenAPI JSON** | http://localhost:8080/api-docs |
| **H2 Console** | http://localhost:8080/h2-console |

**Configuração do H2 Console:**
- JDBC URL: `jdbc:h2:mem:categorizacartao`
- User: `sa`
- Password: *(deixar vazio)*

## Testando com Postman

Importe o arquivo `categorizaCartao.postman_collection.json` no Postman.

A collection contém 10 cenários pré-configurados com assertions automáticas:

| # | Cenário | Resultado esperado |
|---|---------|-------------------|
| 1 | Oferta A aprovada | 201 + APROVADA |
| 2 | Oferta B aprovada (CASHBACK + SALA_VIP) | 201 + ambos ativados |
| 3 | Oferta C aprovada (todos os benefícios) | 201 + PONTOS + SALA_VIP + SEGURO_VIAGEM |
| 4 | Oferta A com SALA_VIP solicitado | 201 + SALA_VIP removido |
| 5 | Oferta B com renda insuficiente | 201 + REJEITADA |
| 6 | Oferta C com tempo de conta insuficiente | 201 + REJEITADA |
| 7 | CASHBACK + PONTOS juntos | 422 |
| 8 | Dados inválidos (CPF ausente) | 400 + detalhes |
| 9 | Consultar proposta por ID | 200 + histórico |
| 10 | ID inexistente | 404 |

> Execute os requests em ordem: o teste 1 salva automaticamente o `propostaId` na variável de coleção, que é usada pelo teste 9.

## Testes unitários

```bash
mvn test
```

Cobertura dos testes:

| Classe | O que é testado |
|--------|----------------|
| `ElegibilidadeServiceTest` | Todas as regras de elegibilidade por oferta e filtragem de benefícios (17 cenários) |
| `ProcessarPropostaUseCaseImplTest` | Conflito de benefícios, rejeição, aprovação e registro de eventos |
| `ConsultarPropostaUseCaseImplTest` | Busca por ID existente e inexistente |
