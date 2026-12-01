# BarberTime | Sistema de Agendamento para Barbearias

**Aluno:** Pedro Henrique da Silva Sousa  
**Curso:** Engenharia de Software | **Disciplina:** Engenharia de Software II  
**Instituição:** UNIFAN — Centro Universitário Alfredo Nasser  
**Professor:** Cláudio | **Turma:** ESN3/2026-2

Projeto acadêmico de gerenciamento básico de clientes e agendamentos. A versão demonstrativa usa **Java 21**, servidor HTTP local, interface HTML/CSS/JS, testes JUnit 5 e armazenamento em arquivo binário.

## Execução rápida (IntelliJ IDEA)

1. Abra este projeto no IntelliJ e aguarde o Maven carregar o `pom.xml`.
2. Execute `Maven > Lifecycle > verify` para rodar testes e criar o relatório JaCoCo.
3. Execute a classe **`br.com.barbertime.web.BarberTimeWeb`** pelo triângulo verde.
4. Abra **http://localhost:8765** no navegador.
5. Deixe a execução aberta enquanto utiliza o site. Para parar, clique em **Stop** na aba Run.

**Atenção:** o comando `mvn` pode não existir no terminal Windows; a janela Maven do IntelliJ realiza as mesmas tarefas.

## Funções disponíveis

- Consultar clientes, barbeiros, serviços e agenda;
- Cadastrar novos clientes;
- Marcar um atendimento para um barbeiro e serviço;
- Impedir choque de horários (considerando a duração dos serviços);
- Cancelar agendamentos e liberar horários;
- Salvar clientes e agendamentos em `data/barbertime.dat` e recuperá-los após reiniciar.

**Limitações:** é uma aplicação **local e acadêmica**; não há autenticação real, banco de dados relacional, edição de barbeiros/serviços na interface, hospedagem pública ou pagamentos. O arquivo de dados local **não é criptografado**. Não utilize informações reais sensíveis.

## Como rodar os testes e ver a cobertura

- IntelliJ: **Maven > Lifecycle > verify**;
- Abra `target/site/jacoco/index.html`;
- Leia o percentual **Total > Instructions > Cov.** (não confundir com a taxa de testes aprovados).

**Meta da rubrica:** cobertura superior a 80% e integração sem erros para a classificação Excelente no critério de testes. **Resultado confirmado no print do JaCoCo enviado em 01/12/2026:** 88% de cobertura de instruções e 84% de ramos no total. O número de testes efetivamente executados deve ser copiado dos relatórios Maven Surefire (não aparece na captura JaCoCo).

## Arquivos da entrega

- [`DOCUMENTACAO.md`](DOCUMENTACAO.md): arquitetura, componentes, execução e rotas HTTP;
- [`MANUAL_USUARIO.md`](MANUAL_USUARIO.md): como usar o sistema;
- [`REVISAO_CODIGO.md`](REVISAO_CODIGO.md): revisão, decisões e pontos pendentes;
- [`RELATORIO_TESTES.md`](RELATORIO_TESTES.md): testes, evidências e preenchimento de cobertura;
- [`ROTEIRO_APRESENTACAO.md`](ROTEIRO_APRESENTACAO.md): fala e demonstração;
- [`CHECKLIST_ENTREGA.md`](CHECKLIST_ENTREGA.md): entrega no formato exigido pelo professor.

**Código:** https://github.com/henriquessousapedro-glitch/BarberTime

## Revisão técnica e revisão cruzada

Leia `REVISAO_CRUZADA_REGISTRO.md`. A análise técnica preliminar já foi organizada, mas a **revisão cruzada independente ainda precisa de revisor/equipe ou professor**, com data, comentários e evidência. Não confunda revisão assistida com parecer de outra equipe.
