# Projeto: API de Gerenciamento de Tarefas

- Stack: Java 21, Spring Boot, PostgreSQL.
- Arquitetura Hexagonal (ports & adapters); proibido colocar regra de negócio em controller.
- Regras centrais: status PENDENTE, EM_ANDAMENTO, CONCLUIDA; `dataConclusao` apenas quando CONCLUIDA (limpar para null se sair de CONCLUIDA); tarefa só conclui se todas as subtarefas estiverem CONCLUIDAS; alterar subtarefa não propaga para a tarefa.não propaga para a tarefa.
- Roadmap por ciclos:
  - Ciclo 1: Base + domínio/regras + testes
  - Ciclo 2: REST + validações + erros + persistência PostgreSQL
  - Ciclo 3: JWT
  - Ciclo 4: Docker/docker-compose + Swagger/OpenAPI + README
- Fora do escopo até os ciclos finais: JWT, Docker/docker-compose, Swagger/OpenAPI.
- Fluxo de trabalho: ler arquivos relevantes e apresentar plano antes de editar; mudanças mínimas; rodar testes ao final.

## Arquitetura Hexagonal (Obrigatório)
- Pacote base: `tarefas`
- Estrutura de pacotes:
  - `application.ports.in` (interfaces dos casos de uso)
  - `application.ports.out` (interfaces de persistência e serviços externos)
  - `application.usecase` (implementação e orquestração dos casos de uso)
  - `domain.exception` (exceções de regra de negócio e validações de domínio)
  - `domain.model` (entidades e objetos de valor puros)
  - `domain.service` (regras e políticas de domínio puras)
  - `infrastructure.config` (beans e wiring de portas; OpenAPI/Swagger apenas nos ciclos finais)
  - `infrastructure.persistence.adapter` (implementações das ports de saída)
  - `infrastructure.persistence.entity` (entidades JPA)
  - `infrastructure.persistence.mapper` (conversores entre domain.model e entity)
  - `infrastructure.persistence.repository` (interfaces Spring Data JPA)
  - `infrastructure.security` (JWT e Spring Security — apenas em ciclo posterior)
  - `infrastructure.web` (controllers REST, DTOs e ExceptionHandler — a partir do Ciclo 2)
- **Proibido** usar anotações de Spring, JPA (`@Entity`) ou Jackson dentro de `domain` e `application.ports`.