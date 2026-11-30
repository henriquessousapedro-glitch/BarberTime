# BarberTime — Interface Web (demonstração acadêmica)

**Curso:** Engenharia de Software  
**Disciplina:** Engenharia de Software II  
**Aluno:** Pedro Henrique da Silva Sousa  
**Projeto:** BarberTime — Sistema de Agendamento para Barbearias

## O que foi acrescentado

A aplicação agora possui um painel web local com identidade visual escura e destaques dourados, inspirado no protótipo do Figma. O navegador conversa com um servidor Java e utiliza a classe **AgendamentoService** para aplicar as regras de agendamento.

Funcionalidades demonstráveis:

1. Dashboard com quantidade de agendamentos ativos, clientes, barbeiros e valores previstos.
2. Agenda completa com status e opção de cancelar agendamentos ativos.
3. Formulário para criar reservas e detectar conflitos de horário.
4. Cadastro de novos clientes.
5. Consulta dos barbeiros e serviços cadastrados na demonstração.

## Como executar

1. Abra o projeto **BarberTime** no IntelliJ IDEA com **Java 21**.
2. Na janela Maven, use **Reload All Maven Projects** se os novos arquivos não aparecerem.
3. Abra `src/main/java/br/com/barbertime/web/BarberTimeWeb.java`.
4. Clique no triângulo verde ao lado do `main` para executar.
5. No navegador do mesmo computador, acesse **http://localhost:8765**.
6. Para encerrar, clique em **Stop** no IntelliJ.

Se a porta 8765 estiver ocupada, configure a opção da JVM `-Dbarbertime.port=8766` na configuração de execução e acesse `http://localhost:8766`.

## Como demonstrar ao professor

1. Abra o painel e apresente os dados de exemplo.
2. Vá em **Novo agendamento**, selecione **Carlos Mendes** e **Corte masculino**.
3. Tente reservar o mesmo dia do registro de exemplo, às **09:15**. O servidor deverá recusar porque existe um corte às **09:00** com duração de 30 minutos.
4. Faça outra reserva às **09:30**: ela deve ser aceita.
5. Abra **Agenda** e cancele uma reserva para mostrar a liberação do horário.
6. Abra **Clientes** e adicione um cliente demonstrativo.
7. Mostre o resultado dos testes JUnit na aba Maven → Lifecycle → test.

**Observação:** os dados de demonstração são criados para o *dia seguinte ao dia em que o aplicativo é iniciado*. Adapte a data ao dia exibido na agenda se necessário.

## Detalhes técnicos

- Linguagem: Java 21.
- Servidor HTTP: `com.sun.net.httpserver.HttpServer` (módulo incluso no JDK).
- Interface: HTML, CSS e JavaScript, carregados de `src/main/resources/barbertime/index.html`.
- Regras de negócio: classe já existente `AgendamentoService`.
- Rotas HTTP: `GET /api/dados`, `POST /api/agendamentos`, `POST /api/cancelar`, `POST /api/clientes`.
- Acesso restrito ao computador local (`127.0.0.1`).
- Sem novas dependências do Maven; `pom.xml`, `App.java` e todas as classes anteriores são preservadas.

## Limitações desta etapa

Este é um **protótipo funcional local**, não a versão final de produção. O sistema ainda não usa banco de dados, autenticação nem armazenamento persistente. Os clientes e agendamentos criados durante a execução são perdidos quando o aplicativo é encerrado. Os cadastros iniciais são fictícios. Não se deve apresentar esta versão como um sistema completo implantado na internet.

Os 8 testes JUnit já aprovados são uma evidência da lógica `AgendamentoService`. Essa aprovação **não mede**, por si só, a cobertura total do código. A cobertura deve ser avaliada pelo relatório JaCoCo (`Maven → Lifecycle → verify` e `target/site/jacoco/index.html`).

## Próximos passos

Persistência em banco de dados; autenticação e autorização; ampliar testes (inclusive integração HTTP); documentar componentes; revisão/refatoração; entrega do repositório e apresentação final.
