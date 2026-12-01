# Checklist de entrega — BarberTime IV e V

**Leia antes de enviar. A rubrica fotografada contém quatro critérios de 20% cada; a soma visível é 80%, portanto não é seguro inventar a pontuação dos 20% restantes.**

- [ ] Rodar **Maven → Lifecycle → verify** e confirmar `BUILD SUCCESS`.
- [ ] Fotografar ou capturar número real de testes aprovados no terminal.
- [x] Conferir `target/site/jacoco/index.html`: print fornecido comprova **88%** em instruções e **84%** em ramos.
- [ ] Executar o site e confirmar cadastro, agendamento, bloqueio de conflito e cancelamento.
- [ ] Confirmar que cliente **e agendamento** continuam depois de reiniciar o servidor.
- [ ] Conferir `README.md`, `DOCUMENTACAO.md`, `MANUAL_USUARIO.md`, `RELATORIO_TESTES.md` e `REVISAO_CODIGO.md`.
- [ ] Registrar revisão cruzada real com equipe/professor (exigida pela rubrica), usando `REVISAO_CRUZADA_REGISTRO.md` e anexando evidência ou pull request.
- [ ] Salvar prints do navegador, do IntelliJ, do Maven e do JaCoCo.
- [ ] Revisar `git status` e confirmar que `data/`, `target/` e configurações pessoais não foram incluídos.
- [ ] Fazer commit e push da versão validada.
- [ ] Criar tag `v1.0` **somente após** concluir testes, documentação e validação final.
- [ ] Abrir os slides de apresentação e ensaiar a demonstração.
- [ ] Entregar **obrigatoriamente no formato disponibilizado pelo professor**; o GitHub por si só pode não bastar.

## Git — comandos depois de conferir os arquivos

```powershell
git status
git add README.md DOCUMENTACAO.md MANUAL_USUARIO.md REVISAO_CODIGO.md RELATORIO_TESTES.md ROTEIRO_APRESENTACAO.md CHECKLIST_ENTREGA.md REVISAO_CRUZADA_REGISTRO.md AUDITORIA_RESUMO.md src/main/java/br/com/barbertime/web/BarberTimeWeb.java src/main/java/br/com/barbertime/model/ src/test/java .gitignore
git diff --cached --stat
git commit -m "Adiciona testes HTTP, revisao e documentacao final"
git push origin main
```

**Versão final (apenas quando estiver validada):**

```powershell
git tag -a v1.0 -m "BarberTime entrega academica v1.0"
git push origin v1.0
```

Se o professor exigir pull request e revisão de outra pessoa, use um branch/PR e registre o link. Um commit feito pelo próprio autor não comprova revisão cruzada.
