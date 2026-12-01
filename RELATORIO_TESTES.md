# BarberTime — Relatório de testes (Projetos IV e V)

**Aluno:** Pedro Henrique da Silva Sousa  
**Disciplina:** Engenharia de Software II — UNIFAN  
**Framework:** JUnit 5  
**Cobertura:** JaCoCo 0.8.13

## 1. Evidências observadas

| Indicador | Antes | Após a ampliação |
|---|---:|---:|
| Cobertura de instruções, total | 28% | **88%** |
| Cobertura de ramos/decisões, total | 25% | **84%** |
| Número de métodos com `@Test` nos seis arquivos de teste | 10 | **64 definidos no código** |
| Quantidade final efetivamente executada/aprovada no computador | 10 confirmados anteriormente | **A confirmar pelo Maven Surefire** |

**Origem:** prints JaCoCo compartilhados pelo aluno (antes e depois). A diferença nas instruções é de **60 pontos percentuais**, e a meta da rubrica (mais de 80%) foi superada. O relatório de cobertura **não informa quantos testes passaram**.

## 2. Cobertura por pacote (JaCoCo mais recente)

| Pacote | Instruções | Ramos |
|---|---:|---:|
| `br.com.barbertime.web` | 93% | 84% |
| `br.com.barbertime.persistence` | 93% | 90% |
| `br.com.barbertime.service` | 100% | 86% |
| `br.com.barbertime.model` | 100% | não aplicável |
| `br.com.barbertime` (App de demonstração) | 0% | 0% |
| **Total** | **88%** | **84%** |

## 3. Escopo dos testes

Os seis arquivos de testes contêm 64 métodos com `@Test` na versão fornecida: 8 testes iniciais da agenda, 2 de persistência, 34 HTTP, 5 de modelo, 8 de revisão da agenda e 7 de revisão da persistência. Eles verificam cadastro, validações, conflito de horário, cancelamento, comportamento HTTP, recuperação de arquivo após reiniciar e situações inválidas. O número de testes definidos **não garante** que todos foram executados em uma execução específica.

## 4. Confirmar o total no IntelliJ (Maven → Lifecycle → verify)

No terminal PowerShell do IntelliJ, após a execução, cole:

```powershell
$arquivos = Get-ChildItem '.\target\surefire-reports\TEST-*.xml' -ErrorAction Stop
$t = 0; $f = 0; $e = 0; $i = 0
foreach ($arquivo in $arquivos) {
  [xml]$xml = Get-Content -LiteralPath $arquivo.FullName
  $t += [int]$xml.testsuite.tests
  $f += [int]$xml.testsuite.failures
  $e += [int]$xml.testsuite.errors
  $i += [int]$xml.testsuite.skipped
}
"Executados: $t | Falhas: $f | Erros: $e | Ignorados: $i"
```

**Registre aqui o resultado real:**

- Executados: __________
- Falhas: __________
- Erros: __________
- Ignorados: __________
- Build: `BUILD SUCCESS` [ ] sim [ ] não
- Data e commit analisado: __________ / `03c67ff` (confirmar HEAD antes da entrega)

## 5. Prints para o relatório final

- Terminal com `Tests run`, `Failures`, `Errors`, `Skipped` e `BUILD SUCCESS`;
- Página `target/site/jacoco/index.html` com a linha Total (88% / 84%);
- Tela real de clientes e agendamentos (não somente o Figma);
- Demonstração do bloqueio de conflito;
- Persistência do mesmo cliente e agendamento antes/depois de reiniciar.

**Nota metodológica:** testes aprovados e cobertura são indicadores diferentes; nenhum percentual de cobertura garante, sozinho, ausência de defeitos.
