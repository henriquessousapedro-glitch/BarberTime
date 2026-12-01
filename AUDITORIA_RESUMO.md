# BarberTime — Auditoria para encerramento (01/12/2026)

## O que pode ser afirmado

- Repositório com commit `03c67ff` confirmando documentação, testes e código.
- JaCoCo, conforme captura do aluno: 88% de instruções e 84% de ramos, acima da meta de mais de 80%.
- Os seis arquivos de teste verificados contêm 64 métodos `@Test`; a contagem de testes **realmente executados** precisa do XML do Surefire (não está no print).
- Manual, documentação técnica, README, revisão técnica e roteiro já existem, mas relatórios antigos tinham resultados em branco.

## Pendências antes de afirmar que está finalizado

1. Copiar do Maven Surefire os testes executados, falhas, erros e ignorados; salvar print do `BUILD SUCCESS`.
2. Revisão cruzada real por colega/equipe ou professor, documentada com nome, data, observações e evidência/PR.
3. Guardar prints reais do sistema, conflito de agenda, persistência e JaCoCo para o relatório renovado.
4. Atualizar GitHub com a documentação corrigida; criar/taguear `v1.0` somente após validação; entregar no formato do professor.

## Pontos de atenção

- O slide 6 usa imagem do **protótipo Figma**; substituir por print real quando possível, não alegar que a imagem prova execução da aplicação.
- O sistema é local, guarda registros em arquivo binário e não oferece autenticação real nem banco SQL. Não chamá-lo de plataforma pública pronta para produção.
- Há risco de divergência entre memória e arquivo em caso de falha de gravação; registrar como limitação futura.
