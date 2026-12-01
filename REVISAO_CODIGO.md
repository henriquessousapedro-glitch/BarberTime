# BarberTime — Revisão técnica preliminar e refatoração

**Aluno:** Pedro Henrique da Silva Sousa  
**Projeto:** BarberTime — Engenharia de Software II / UNIFAN  
**Referência analisada:** commit `03c67ff` e pacote da atualização final  
**Natureza:** análise técnica assistida; **não é uma revisão cruzada independente**

## Melhorias efetivamente identificadas no código

1. **Separação de responsabilidades:** `AgendamentoService` calcula conflitos e realiza operações de reserva; `BarberTimeWeb` atende HTTP; `PersistenciaLocal` guarda e carrega os registros.
2. **Teste isolado do servidor:** `BarberTimeWeb.iniciarServidor(Path, int)` permite usar porta e arquivos temporários nas provas de integração.
3. **Armazenamento cauteloso:** `PersistenciaLocal.salvar` grava em arquivo temporário antes de substituí-lo; tenta movimentação atômica quando disponível.
4. **Segurança de uso local:** o servidor é vinculado a `127.0.0.1`; o README esclarece que não há autenticação, banco SQL nem criptografia dos registros.
5. **Tratamento de conflito:** agendamentos cancelados não bloqueiam a agenda; a sobreposição leva em conta a duração do serviço.

## Recomendações observadas na revisão

| Prioridade | Arquivo/componente | Observação e encaminhamento |
|---|---|---|
| Média | `BarberTimeWeb.java` | Uma operação é alterada em memória antes do `salvarEstado()`. Se a gravação falhar, o estado em memória pode divergir do arquivo. Para produção, implementar rollback/transação; para entrega, documentar a limitação. |
| Baixa | `BarberTimeWeb.java` | Conferir o caminho completo das rotas `/api/...` além do método HTTP; o `HttpServer` despacha por prefixo. Incluir teste para `/api/dados-extra`. |
| Média | Catálogo de barbeiros/serviços | O catálogo é fixo no código e não possui cadastro administrativo. Declarar claramente como limitação da versão acadêmica. |
| Alta antes de publicar | Segurança | Sem login, controle de acesso ou proteção do arquivo local; manter o servidor apenas em `127.0.0.1`, sem dados sensíveis reais. |
| Baixa | JavaDoc | Há comentários nas classes, mas os métodos públicos poderiam ter documentação mais completa para o nível Excelente. |

**Observação:** recomendações são pontos de evolução; não se afirma que foram corrigidos sem teste e novo commit. Os testes e a cobertura já demonstrados (88% de instruções; 84% de ramos) não substituem revisão por outra equipe.

## Revisão cruzada da rubrica

**Status: PENDENTE de avaliação real por revisor externo ou professor.**  
A rubrica recomenda revisão de outra equipe (ou do professor) e revisão detalhada via pull request para a faixa Excelente. Use `REVISAO_CRUZADA_REGISTRO.md` para guardar a avaliação, autor, data, comentários e correções. Não informe revisão cruzada concluída antes disso.
