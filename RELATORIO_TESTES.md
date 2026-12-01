# BarberTime — Relatório de testes (Etapas IV e V)

**Aluno:** Pedro Henrique da Silva Sousa  
**Framework:** JUnit 5 | **Cobertura:** JaCoCo 0.8.13

## 1. Evidência já obtida antes da atualização

- **10 testes aprovados** no IntelliJ, conforme resultado informado pelo aluno.
- **Cobertura JaCoCo original:** 28% de instruções e 25% de ramos, conforme captura enviada.
- A maior lacuna estava em `br.com.barbertime.web`, que tinha **0%** de instruções cobertas.

## 2. Ampliação do plano de testes

Foram acrescentados testes de integração HTTP utilizando servidor local em porta aleatória e dados temporários, além de testes adicionais de classes Java, regras de negócio e persistência:

- Página inicial, `index.html`, favicon e rotas não encontradas;
- Consulta de dados, cadastro de cliente e validações dos campos;
- Agendamento, conflito, uso de barbeiro diferente, horário inválido e IDs inválidos;
- Cancelamento, recancelamento e liberação de horário;
- Recuperação de cliente e reserva após reiniciar o servidor;
- Falhas de arquivo, versão inválida, contagens incorretas e referências ausentes;
- Construtores, getters/setters e regras de restauração dos IDs.

## 3. Como preencher o resultado final

No IntelliJ, execute **Maven → Lifecycle → verify**. Confira o texto `Tests run` e `BUILD SUCCESS`. Depois abra `target/site/jacoco/index.html`.

| Indicador | Antes | Depois (preencher após executar) |
|---|---:|---|
| Testes executados | 10 | ______ |
| Falhas | 0, segundo o aluno | ______ |
| Erros | 0, segundo o aluno | ______ |
| Cobertura de instruções (Total) | 28% | ______% |
| Cobertura de ramos (Total) | 25% | ______% |

**Não confundir:** ter 100% dos testes aprovados não quer dizer 100% de cobertura. Para a faixa Excelente, a rubrica pede **mais de 80% de cobertura** (não apenas 80%). Se o novo relatório ficar abaixo disso, adicionar novos testes até superar a meta.

## 4. Evidências para anexar

1. Print do terminal do Maven com total de testes e `BUILD SUCCESS`;
2. Print do relatório JaCoCo mostrando a linha **Total**;
3. Print do navegador exibindo cadastro e agendamento;
4. Evidência da persistência após reinício do servidor.

**Atenção:** este arquivo é um modelo de relatório já contextualizado, mas a cobertura final **não está preenchida** porque depende da execução atualizada no computador do aluno.
