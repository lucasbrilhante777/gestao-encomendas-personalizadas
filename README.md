# Gestão de Encomendas Personalizadas

API REST para uma pequena empresa que produz e vende produtos personalizados sob encomenda
(aniversários, casamentos, eventos corporativos...). O sistema substitui o controle espalhado em
celulares, cadernos e planilhas por uma fonte única e confiável sobre cada encomenda: o que foi
pedido, o que mudou, se há material, em que dia cabe na produção, quanto já foi pago e quando foi entregue.

## 1. Problema priorizado

O problema central é a falta de uma fonte única de informação sobre a encomenda. Dele derivam os
prejuízos relatados pelo proprietário:

| Sintoma relatado | Causa | Como o sistema resolve |
|---|---|---|
| Produto feito com informação antiga | Alteração do cliente fica no WhatsApp do atendente | Alteração é registrada na encomenda, a personalização do item é versionada e a produção precisa confirmar ciência; enquanto houver alteração pendente, a produção não inicia nem conclui |
| Prazos prometidos em dias lotados | Ninguém enxerga todos os compromissos | Agenda de produção com capacidade diária; a confirmação é bloqueada se o dia não comporta, sugerindo a próxima data livre |
| Produção parada por falta de material / compras em excesso | Não se sabe o que cada produto consome | Ficha técnica por produto; ao iniciar a produção o estoque é verificado e baixado; relatório de necessidade de compra com a quantidade exata |
| Entrega sem conferir o pagamento | Sinal e parciais anotados de forma solta | Pagamentos registrados por encomenda (sinal, parcial, quitação) e entrega bloqueada com saldo devedor |
| "Está pronta na data?" demora para responder | Informação distribuída entre pessoas | Endpoint de situação com status, dias para entrega, saldo e pendências |
| Não sabe o que dá lucro | Custos não são apurados | Custo de material apurado na produção; relatório de rentabilidade com margem e retrabalhos |

### Escopo da 1ª versão

Contempla: cadastro de clientes, colaboradores, materiais e produtos (com ficha técnica);
registro e acompanhamento de encomendas; alterações com confirmação da produção; agenda de capacidade;
controle de estoque e necessidade de compra; pagamentos; entrega; relatórios de situação, risco e rentabilidade.

Fica de fora (versões futuras): autenticação/perfis de acesso, integração automática com
WhatsApp/Instagram, emissão de nota fiscal, interface web/mobile (a API já permite construí-la),
notificações ao cliente, agenda distribuída por dia de produção (hoje a carga é contada no dia da entrega).

---

## 2. Arquitetura

Monólito modular em camadas (layered architecture organizada por funcionalidade — package by feature),
seguindo a mesma estrutura do projeto de referência da disciplina.

### Justificativa

- Negócio: uma empresa de 8 pessoas, com orçamento limitado, precisa de algo simples de implantar e manter.
  Um único serviço Spring Boot + um banco PostgreSQL rodam em um servidor barato; não há necessidade de microsserviços.
- Complexidade do sistema: o domínio é pequeno, mas tem regras importantes (fluxo de status, bloqueios
  de entrega/produção). As regras ficam dentro das entidades (métodos de domínio como `confirmar()`,
  `registrarEntrega()`), e não em setters genéricos — isso garante que nenhuma camada burle uma regra.
- Desenvolvimento: o projeto foi feito individualmente, e a divisão em camadas
  (`controller → service → repository`) é um padrão conhecido, simples de manter por uma pessoa só.
  A separação por módulo (`cliente`, `encomenda`, `pagamento`...) permite desenvolver cada funcionalidade
  em uma branch própria. Se o projeto crescer e ganhar mais desenvolvedores, cada um pode assumir um
  módulo, com poucos conflitos no Git.

### Organização do código

```
src/main/java/br/edu/uniesp/encomendas
├── GestaoEncomendasApplication.java
├── config/
│   ├── EncomendasProperties.java        # parâmetros do negócio (capacidade diária, alerta de prazo)
│   └── exception/GlobalExceptionHandler.java   # erros padronizados (ProblemDetail / RFC 9457)
├── shared/
│   └── exception/                       # RecursoNaoEncontradoException, RegraNegocioException
└── internal/                            # um pacote por módulo de negócio
    ├── cliente/       ├── controller  ├── dto  ├── entity  ├── mapper  ├── repository  └── service
    ├── colaborador/   (mesma estrutura)
    ├── material/      (mesma estrutura)
    ├── produto/       (mesma estrutura)  + ProdutoMaterialEntity (ficha técnica)
    ├── encomenda/     (mesma estrutura)  + Item, Alteração, HistoricoStatus
    ├── pagamento/     (mesma estrutura)
    ├── entrega/       (mesma estrutura)
    └── agenda/        ├── controller  ├── dto  └── service   (não tem tabela própria)

src/main/resources
├── application.yaml / application-local.yaml / application-postgres.yaml
└── db/
    ├── migration/   V1..V12 — criação das tabelas (Flyway)
    └── seed/        V100 — dados de exemplo (apenas perfil local)
```

| Camada | Responsabilidade |
|---|---|
| `controller` | Recebe HTTP, valida o corpo (`@Valid`) e delega ao service |
| `dto` | `record`s de entrada (`...Request`) e saída (`...Response`) — a entidade nunca é exposta |
| `mapper` | Conversão entidade ⇄ DTO (classes utilitárias estáticas) |
| `service` | Orquestra o caso de uso e a transação (`@Transactional`); busca entidades de outros módulos pelo service deles |
| `entity` | Entidades JPA com métodos modificadores de domínio que aplicam as regras de negócio |
| `repository` | Interfaces Spring Data JPA |

---

## 3. Modelo de domínio

![Diagrama de classes](docs/diagrama-classes.png)

Arquivos do diagrama: [`docs/diagrama-classes.png`](docs/diagrama-classes.png) ·
[`docs/diagrama-classes.svg`](docs/diagrama-classes.svg) · fonte Mermaid [`docs/diagrama-classes.mmd`](docs/diagrama-classes.mmd)

### Relacionamentos JPA

| Relacionamento | Tipo | Observação |
|---|---|---|
| Encomenda → Cliente | `@ManyToOne` / `@OneToMany` | cliente possui várias encomendas |
| Encomenda → ItemEncomenda | `@OneToMany` (cascade, orphanRemoval) | itens fazem parte do agregado |
| Encomenda → AlteracaoEncomenda | `@OneToMany` | histórico de mudanças do cliente |
| Encomenda → HistoricoStatusEncomenda | `@OneToMany` | auditoria de cada mudança de status |
| Encomenda → Pagamento | `@OneToMany` | sinal, parciais e quitação |
| Encomenda → Entrega | `@OneToOne` | uma encomenda tem no máximo uma entrega |
| Encomenda ⇄ Colaborador | `@ManyToMany` (tabela `encomenda_responsaveis`) | responsáveis pela encomenda |
| ItemEncomenda → Produto | `@ManyToOne` | |
| Produto → ProdutoMaterial → Material | `@OneToMany` + `@ManyToOne` | ficha técnica com quantidade por unidade |
| Alteração / Pagamento / Entrega → Colaborador | `@ManyToOne` | quem registrou, quem recebeu, quem entregou |

### Fluxo de status da encomenda

```mermaid
stateDiagram-v2
    [*] --> RECEBIDA
    RECEBIDA --> CONFIRMADA: confirmar() [tem itens e cabe na agenda]
    CONFIRMADA --> EM_PRODUCAO: iniciarProducao() [material ok e sem alteração pendente]
    CONFIRMADA --> AGUARDANDO_MATERIAL: falta material
    AGUARDANDO_MATERIAL --> EM_PRODUCAO: material chegou
    EM_PRODUCAO --> PRONTA: marcarComoPronta() [sem alteração pendente]
    PRONTA --> EM_PRODUCAO: alteração do cliente (retrabalho)
    PRONTA --> ENTREGUE: registrarEntrega() [saldo = 0]
    RECEBIDA --> CANCELADA
    CONFIRMADA --> CANCELADA
    AGUARDANDO_MATERIAL --> CANCELADA
    EM_PRODUCAO --> CANCELADA
    PRONTA --> CANCELADA
    ENTREGUE --> [*]
    CANCELADA --> [*]
```

---

## 4. Endpoints

| Módulo | Método e rota | Descrição |
|---|---|---|
| Clientes | `POST /clientes` · `GET /clientes` · `GET /clientes/{id}` · `PATCH /clientes/{id}` · `PATCH /clientes/{id}/ativar` · `PATCH /clientes/{id}/inativar` | CRUD |
| Colaboradores | `POST/GET /colaboradores` · `GET/PATCH /colaboradores/{id}` · `PATCH .../ativar` · `PATCH .../inativar` | CRUD |
| Materiais | `POST/GET /materiais` · `GET/PATCH /materiais/{id}` · `POST /materiais/{id}/entradas` · `PATCH /materiais/{id}/ajuste-estoque` | estoque |
| | `GET /materiais/abaixo-do-minimo` · `GET /materiais/necessidade-compra` | o que comprar |
| Produtos | `POST/GET /produtos` · `GET/PATCH /produtos/{id}` · `PUT /produtos/{id}/materiais` · `DELETE /produtos/{id}/materiais/{materialId}` | catálogo + ficha técnica |
| Encomendas | `POST /encomendas` · `POST /encomendas/{id}/itens` · `DELETE /encomendas/{id}/itens/{itemId}` | cadastro |
| | `PATCH /encomendas/{id}/confirmar` · `/iniciar-producao` · `/pronta` · `/cancelar` · `/data-entrega` · `/desconto` | fluxo |
| | `POST /encomendas/{id}/alteracoes` · `PATCH /encomendas/{id}/alteracoes/{alteracaoId}/ciencia` · `GET /encomendas/alteracoes-pendentes` | alterações |
| | `PUT/DELETE /encomendas/{id}/responsaveis/{colaboradorId}` | responsáveis |
| | `GET /encomendas?status=&clienteId=&dataInicio=&dataFim=` · `GET /encomendas/{id}` · `GET /encomendas/{id}/situacao` · `GET /encomendas/codigo/{codigo}/situacao` · `GET /encomendas/em-risco` | consultas |
| | `GET /encomendas/rentabilidade?inicio=&fim=` | relatório |
| Pagamentos | `POST /encomendas/{id}/pagamentos` · `GET /encomendas/{id}/pagamentos` · `GET /pagamentos/pendentes` | financeiro |
| Entrega | `POST /encomendas/{id}/entrega` · `GET /encomendas/{id}/entrega` | entrega |
| Agenda | `GET /agenda?inicio=&fim=` · `GET /agenda/disponibilidade?data=&minutosNecessarios=` | capacidade |

Todas as requisições estão prontas no Insomnia: [`docs/insomnia-colecao.json`](docs/insomnia-colecao.json) (ver seção 5).

Erros seguem o padrão `ProblemDetail`: 400 validação, 404 recurso não encontrado, 422 regra de negócio violada.

---

## 5. Como executar

Pré-requisito: JDK 21. O Maven não precisa estar instalado (o projeto usa o wrapper `mvnw`).

### Modo local (H2 em memória + dados de exemplo)

```bash
./mvnw spring-boot:run
```
No Windows (PowerShell): `.\mvnw.cmd spring-boot:run`

> Se aparecer `JAVA_HOME not found`, aponte para o JDK 21 antes de rodar, por exemplo:
> `$env:JAVA_HOME = "C:\caminho\do\jdk-21"`

- API: http://localhost:8080
- Console do H2: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:encomendas`, usuário `sa`, sem senha)
- Os dados de exemplo (5 colaboradores, 2 clientes, 5 materiais e 3 produtos com ficha técnica) são
  carregados automaticamente por `db/seed/V100__dados_exemplo.sql`.

Também é possível rodar pelo IntelliJ: abrir a pasta do projeto e executar a classe `GestaoEncomendasApplication`.

### Testando a API com o Insomnia

1. No Insomnia, use Import e escolha o arquivo `docs/insomnia-colecao.json`.
2. A coleção "Gestão de Encomendas Personalizadas" tem 65 requisições em 9 pastas. O ambiente já define
   `base_url` (`http://localhost:8080`) e `data_entrega` (data usada nas encomendas).
3. Com a aplicação recém iniciada, execute a pasta "1. Demonstração" em ordem: ela mostra o fluxo completo de uma
   encomenda, incluindo os bloqueios (produção com alteração não vista e entrega com saldo devedor).
4. As demais pastas podem ser executadas em seguida, na ordem em que aparecem.

Os ids usados nas requisições consideram o banco recém iniciado. Como o H2 fica em memória, reiniciar a aplicação
volta tudo ao estado inicial.

### Com PostgreSQL (Docker)

```bash
docker compose -f docker/docker-compose.yml up -d
SPRING_PROFILES_ACTIVE=postgres ./mvnw spring-boot:run
```

No Windows (PowerShell):

```powershell
docker compose -f docker/docker-compose.yml up -d
$env:SPRING_PROFILES_ACTIVE = "postgres"
.\mvnw.cmd spring-boot:run
```

Se a porta 5432 já estiver em uso por outro PostgreSQL, suba o container em outra porta e aponte a aplicação para ela:

```powershell
$env:POSTGRES_PORTA = "5433"
docker compose -f docker/docker-compose.yml up -d
$env:SPRING_PROFILES_ACTIVE = "postgres"
$env:DB_URL = "jdbc:postgresql://localhost:5433/encomendas"
.\mvnw.cmd spring-boot:run
```

As tabelas são criadas pelo Flyway (`db/migration`). Nesse perfil não há dados de exemplo: o banco começa vazio
e os dados ficam salvos entre execuções. Variáveis opcionais: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`,
`SERVER_PORT`, `CAPACIDADE_DIARIA_MINUTOS`, `POSTGRES_PORTA`.

### Testes

```bash
./mvnw test
```
Inclui testes das regras de negócio da encomenda (`EncomendaEntityTest`) e um teste que sobe a aplicação,
aplica as migrations e valida o mapeamento JPA contra o banco (`ddl-auto: validate`).

---

## 6. Organização do trabalho (Git/GitHub)

O projeto foi desenvolvido individualmente. Em vez de dividir o trabalho entre integrantes, cada conjunto
de funcionalidades foi desenvolvido em uma branch própria e integrado à `main` por Pull Request.

Fluxo: atualizar a `main` → criar uma branch `feature/...` → commits pequenos e descritivos → push → Pull Request para a `main`.

| Branch | Pull Request | Escopo | Depende de |
|---|---|---|---|
| `feature/cadastros-base` | #1 | clientes, colaboradores, materiais (estoque e necessidade de compra) e produtos (ficha técnica) | — |
| `feature/cadastro-encomendas` | #2 | agenda de capacidade, cadastro e fluxo de encomendas, alterações com ciência da produção, consultas e testes | cadastros-base |
| `feature/controle-pagamentos` | #3 | pagamentos (sinal, parcial, quitação), pendentes de recebimento, entrega e roteiro de demonstração | cadastro-encomendas |

Ordem de integração: os cadastros base vêm primeiro, porque a encomenda usa cliente, produto e colaborador.
Pagamentos e entrega dependem da encomenda.

Próximas funcionalidades sugeridas para novas branches: `feature/autenticacao` (perfis de acesso),
`feature/interface-web` e `feature/notificacoes-cliente`.

Padrão de mensagens de commit: `feat: ...`, `fix: ...`, `docs: ...`, `test: ...`, `refactor: ...`.

---

## 7. Tecnologias

Java 21 · Spring Boot 4 (Web MVC, Data JPA, Validation) · Hibernate · Flyway · PostgreSQL 17 · H2 · Lombok · JUnit 5 · Docker Compose
