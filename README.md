# Appointment Scheduling API

API RESTful para agendamento de consultas e gestão de disponibilidades, desenvolvida com **Java 21**, **Spring Boot 3.4+**, **Spring Security (JWT & RBAC)** e **PostgreSQL**.

## Funcionalidades e Arquitetura

* **Autenticação e Segurança:** autenticação *stateless* via JWT (`JwtTokenFilter`), controlo de acesso baseado em perfis (`ROLE_ADMIN`, `ROLE_PROVIDER`, `ROLE_CLIENT` com `@PreAuthorize`) e `DaoAuthenticationProvider` com `CustomUserDetailsService`.
* **Administração de Utilizadores (`/admin/users`):** listagem paginada (com filtro opcional por `role`), atualização de perfil (`role`) e ativação/desativação de contas (`active`).
* **Catálogo de Serviços (`/services`):** criação de serviços (`PROVIDER` / `ADMIN`), consulta de serviços ativos paginada (com filtro opcional por `providerId`) e atualização de serviços (`PROVIDER` proprietário ou `ADMIN`).
* **Disponibilidades (`/providers`):** registo de blocos de disponibilidade por dia da semana e intervalo horário (`PROVIDER`), com validação contra sobreposição de blocos ativos, e consulta de disponibilidades por prestador.
* **Agendamentos (`/appointments`):** criação de marcações (`CLIENT`) com validação de data futura, enquadramento no mesmo dia, verificação de disponibilidade ativa e prevenção de conflitos de horário (`PENDING` / `CONFIRMED`), listagem (`CLIENT` / `PROVIDER`) com filtro por `status` e alteração de estado.

## Tecnologias

* Java 21
* Spring Boot 3.4+ (Spring Web, Spring Data JPA, Spring Security, Bean Validation)
* PostgreSQL
* JWT (JSON Web Tokens)
* Maven
* JUnit 5 & Mockito (testes unitários/integração)

## Configuração Local

1. Cria a base de dados no PostgreSQL (ex.: `agendamento_consultas`).
2. Configura as variáveis de ambiente ou propriedades em `src/main/resources/application.properties`:
    * URL, utilizador e palavra-passe do PostgreSQL
    * Segredo e expiração do token JWT
3. Executa a aplicação:

```bash
./mvnw spring-boot:run