# BarberTime — Documentação técnica e do desenvolvedor

**Projeto acadêmico | Pedro Henrique da Silva Sousa | Engenharia de Software II | UNIFAN**

## 1. Finalidade

O BarberTime demonstra um fluxo básico de agendamentos em barbearias: cadastro de clientes, catálogo de profissionais/serviços, criação de atendimentos, validação de conflito e cancelamento, com persistência simples entre reinicializações.

## 2. Tecnologias

| Componente | Tecnologia | Finalidade |
|---|---|---|
| Linguagem | Java 21 | Classes de domínio, regras de negócio e servidor |
| Gerência do projeto | Maven | Compilação, dependências e testes |
| Interface | HTML, CSS e JavaScript | Painel no navegador (preto e dourado) |
| Servidor | `jdk.httpserver.HttpServer` | Rotas HTTP locais |
| Testes | JUnit 5 | Testes unitários e de integração HTTP |
| Cobertura | JaCoCo | Percentual do código exercitado pelos testes |
| Persistência | `DataInputStream` / `DataOutputStream` | Arquivo binário `data/barbertime.dat` |
| Versionamento | Git / GitHub | Histórico e entrega do código |
| Planejamento e protótipo | Taiga / Figma | Kanban e referência visual |

## 3. Arquitetura

```text
Navegador (HTML/CSS/JS)
      | solicita dados por HTTP
      v
BarberTimeWeb.java  (rotas e validacao de formularios)
      |                         |
      v                         v
AgendamentoService.java     PersistenciaLocal.java
(regras de horarios)         (salvar/carregar dados)
      |                         |
      +----> Classes model <----+
      (Cliente, Barbeiro, Servico, Agendamento, StatusAgendamento)
```

### Classes principais

- `Cliente`: ID, nome e telefone.
- `Barbeiro`: ID, nome e especialidade.
- `Servico`: ID, nome, duração em minutos e preço (`BigDecimal`).
- `Agendamento`: ID, data/hora, status e referências aos três cadastros.
- `StatusAgendamento`: `AGENDADO`, `CONFIRMADO`, `CONCLUIDO` e `CANCELADO`.
- `AgendamentoService`: inclui/cria, lista, cancela, verifica conflito e restaura agendamentos.
- `PersistenciaLocal`: grava em arquivo temporário e substitui o arquivo principal ao finalizar; verifica versão e referências ao ler.
- `BarberTimeWeb`: serve a página e recebe os pedidos da interface; responde JSON.

## 4. Execução

**Pré-requisitos:** JDK 21, IntelliJ IDEA e configuração Maven reconhecida pelo IntelliJ.

1. Abra a pasta raiz que contém o `pom.xml`.
2. No IntelliJ: **Maven → Reload All Maven Projects**.
3. Execute **Maven → Lifecycle → verify**.
4. Abra `src/main/java/br/com/barbertime/web/BarberTimeWeb.java` e execute seu `main`.
5. Navegue para `http://localhost:8765`.
6. Pare o servidor pela aba **Run → Stop**.

Em caso de `ERR_CONNECTION_REFUSED`, confirme se `BarberTimeWeb.java` ainda está executando (não execute somente `App.java`, que é uma demonstração no console).

## 5. Endpoints disponíveis

| Método | Rota | Resultado |
|---|---|---|
| GET | `/` e `/index.html` | Interface HTML |
| GET | `/api/dados` | JSON com clientes, barbeiros, serviços e agendamentos |
| POST | `/api/clientes` | Cadastra cliente (`nome`, `telefone`) |
| POST | `/api/agendamentos` | Cria agendamento (`cliente`, `barbeiro`, `servico`, `dataHora`) |
| POST | `/api/cancelar` | Cancela um agendamento (`id`) |

Os formulários POST usam `application/x-www-form-urlencoded`, não JSON. A data deve ser local no formato ISO, por exemplo `2030-05-10T14:30`. O sucesso utiliza códigos HTTP `200` ou `201`; dados inválidos, `400`; rota desconhecida, `404`; método incorreto, `405`.

## 6. Regras de agendamento

- O início precisa estar no futuro;
- O serviço deve ter duração positiva;
- Um mesmo barbeiro não pode atender duas reservas com intervalos sobrepostos;
- O próximo atendimento pode começar exatamente quando o anterior termina;
- Barbeiros diferentes podem atender no mesmo horário;
- Uma reserva cancelada não bloqueia novamente o horário.

**Exemplo:** se Carlos tiver um corte das 09:00 às 09:30, 09:15 para ele será recusado; 09:30 será aceito.

## 7. Persistência local

Os dados são armazenados em `data/barbertime.dat`, caminho relativo à pasta de execução do Java (normalmente a raiz do projeto). O arquivo não deve ser enviado ao GitHub. Ele contém clientes e agendamentos, e usa um catálogo de barbeiros e serviços definido no código. O armazenamento **não é SQLite/MySQL nem criptografado**.

Para fazer um backup dos registros, feche o servidor e copie `data/barbertime.dat` para um local seguro. Não edite o arquivo manualmente. Em caso de arquivo corrompido ou referências incompatíveis, a inicialização falha para evitar leitura silenciosa incorreta.

## 8. Testes

Os testes JUnit incluem: criação/cancelamento, horário sobreposto, horários iguais em barbeiros diferentes, modelos Java, gravação/leitura do arquivo, dados inválidos e rotas web reais. Os testes HTTP usam porta aleatória e arquivos temporários, para **não afetar os seus cadastros reais**.

Para o relatório de cobertura, execute `verify`, abra `target/site/jacoco/index.html` e registre o **Total — Instructions Cov.** em `RELATORIO_TESTES.md`.

## 9. Limites de escopo e segurança

Aplicação demonstrativa somente para `127.0.0.1` (computador local). Não expor diretamente à internet; não há login/autorização, validação completa de concorrência, gestão de usuário, backup automático, configuração de produção ou criptografia do arquivo. Essas melhorias são **trabalhos futuros**, não entregas concluídas.

## 10. Referências do projeto

- Repositório: https://github.com/henriquessousapedro-glitch/BarberTime
- Plano do professor: etapas de ambiente/versionamento, sprints/Taiga, protótipo de interface e implementação, seguidas da rubrica de testes/documentação/revisão/entrega.
