# Dashboard para Gestão de Performance de Carteiras de Investimentos — Backend

Projeto Final da disciplina de **APIs e Microsserviços** (IFSP — Campus Guarulhos, 2026).

**Integrantes:**
- Ana Clara Barbosa dos Anjos (`GU3055477`)
- Halan William da Costa Sousa (`GU3054071`)
- Maria Eduarda Machado Silva (`GU3055469`)
- Naiany Evelyn Lima Sobral (`GU3054845`)

---

## 1. Estrutura do Repositório

O repositório está organizado na branch **`projeto-final`** e contém a evolução arquitetural em duas etapas:

- **Tag `monolito-modular`** (Fase 4): estado do projeto antes da extração, com todos os 5 Bounded Contexts em um único projeto Spring Boot (`monolito/`).
- **HEAD da branch `projeto-final`** (Fase 5): estado distribuído após a extração do contexto de **Cotações e Mercado** para um microsserviço independente:

```text
dashboard-carteiras-backend/
├── monolito/            # Monólito Modular (porta 8080) — Carteiras, Performance (dummy), Tributação (dummy), Usuários (dummy) + ACL RestClient
├── cotacoes-service/    # Microsserviço extraído (porta 8081) — Cotações e Mercado (Arquitetura em Camadas + H2 isolado)
├── docs/                # Documento de Design Técnico (TDD) em PDF
└── README.md
```

Para comparar o antes e o depois da extração via Git:

```bash
git diff --stat monolito-modular..HEAD
```

---

## 2. Pré-requisitos

Para rodar o projeto localmente você só precisa de:

- **Java 21** (JDK 21)
- **Apache Maven 3.9+**

> **Sem instalação de banco de dados:** os dois serviços utilizam **H2 em memória** com dados iniciais já cadastrados automaticamente ao subir (`PETR4`, `MXRF11`, `VALE3`, `IVVB11`, `ITUB4` e uma carteira `"Aposentadoria"` pronta para consulta).

---

## 3. Como Subir os Dois Serviços

Abra **dois terminais** na raiz do repositório:

### Terminal 1 — Microsserviço de Cotações (porta `8081`)

```bash
mvn -f cotacoes-service/pom.xml spring-boot:run
```

### Terminal 2 — Monólito Modular (porta `8080`)

```bash
mvn -f monolito/pom.xml spring-boot:run
```

### Interfaces Visuais (Swagger UI — recomendado para testes fáceis no navegador)

- **Monólito (Carteiras + Módulos Dummy):** http://localhost:8080/swagger-ui.html
- **Microsserviço de Cotações:** http://localhost:8081/swagger-ui.html

---

## 4. Demonstração do Fluxo Ponta a Ponta (via `curl`)

Com os dois serviços no ar, execute os passos abaixo:

### Passo 1 — Consultar a posição da carteira inicial (Monólito `8080` → `cotacoes-service` `8081`)

```bash
curl -s http://localhost:8080/api/carteiras/1/posicao
```

O monólito busca as transações da carteira `1` ("Aposentadoria") em seu próprio banco H2 e chama `GET http://localhost:8081/api/cotacoes/{ticker}` via `RestClient` (Camada Anticorrupção) para calcular patrimônio atual, lucro/prejuízo e rentabilidade.

### Passo 2 — Atualizar a cotação de `WEGE3` sob demanda no microsserviço (demonstrando Fallback — HU18/HU20)

```bash
curl -s -X POST http://localhost:8081/api/cotacoes/WEGE3/atualizar
```

Como `WEGE3` não está no provedor primário simulado, o `cotacoes-service` aciona automaticamente o `ProvedorSecundarioFallback` (`usouFallback: true`) e persiste a cotação (`R$ 54,20`).

### Passo 3 — Criar uma nova carteira no Monólito (HU01)

```bash
curl -s -X POST http://localhost:8080/api/carteiras \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Crescimento",
    "objetivo": "Acoes de crescimento",
    "prazo": "Medio prazo",
    "perfilRisco": "ARROJADO"
  }'
```

### Passo 4 — Registrar uma compra de `WEGE3` nessa nova carteira (HU04)

```bash
curl -s -X POST http://localhost:8080/api/carteiras/2/compras \
  -H "Content-Type: application/json" \
  -d '{
    "ticker": "WEGE3",
    "quantidade": 50,
    "precoUnitario": 48.00,
    "taxas": 5.00,
    "dataOperacao": "2026-10-01"
  }'
```

### Passo 5 — Consultar a posição da nova carteira (integração ponta a ponta)

```bash
curl -s http://localhost:8080/api/carteiras/2/posicao
```

O monólito retorna `totalInvestido: 2405.00`, `patrimonioAtual: 2710.00`, `lucroPrejuizoTotal: 305.00` e `rentabilidadeTotalPercentual: 12.68%` usando a cotação recém-atualizada no `cotacoes-service`.

### Passo 6 — Testar os endpoints Dummy dos demais contextos

```bash
curl -s http://localhost:8080/api/performance/carteiras/1/rentabilidade-real
curl -s http://localhost:8080/api/tributacao/carteiras/1/estimativa
curl -s http://localhost:8080/api/usuarios/me
```

### Passo 7 — Experimento de Falha da Fase 6 (Acoplamento Síncrono)

1. Pare o `cotacoes-service` (`Ctrl + C` no Terminal 1).
2. Execute novamente no Monólito:

```bash
curl -i http://localhost:8080/api/carteiras/1/posicao
```

O monólito não consegue obter as cotações e responde **HTTP `503 Service Unavailable`** com uma mensagem padronizada informando a indisponibilidade do `cotacoes-service`.

---

## 5. Executar os Testes Automatizados

```bash
mvn -f cotacoes-service/pom.xml test
mvn -f monolito/pom.xml test
```
