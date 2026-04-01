# Sistema de Gestão de Aventureiros — TP2

## Pré-requisitos
- Java 17+
- Maven 3.8+
- Docker Desktop

## 1. Iniciar o banco de dados
No Docker Desktop, clique no botão ▷ (play) no container **postgres-tp2**.

Ou pelo PowerShell:
```bash
docker start postgres-tp2
```

## 2. Executar a aplicação
No IntelliJ: clique em **Run** na classe `AventureirosApplication`

Ou pelo terminal:
```bash
mvn spring-boot:run
```

## 3. Executar os testes
```bash
mvn test
```

## Conexão com o banco
- URL: `jdbc:postgresql://localhost:5433/postgres`
- Usuário: `postgres`
- Senha: `postgres`

## Estrutura
```
audit/entity/       → Organization, Usuario, Role, Permission, ApiKey, AuditEntry
audit/repository/   → OrganizationRepository, UsuarioRepository, RoleRepository
aventura/entity/    → Aventureiro, Companheiro, Missao, ParticipacaoMissao + enums
aventura/repository/→ AventureiroRepository, MissaoRepository, ParticipacaoMissaoRepository
```
