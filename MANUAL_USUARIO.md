# BarberTime — Manual do usuário

**Projeto demonstrativo | Pedro Henrique da Silva Sousa**

## Como abrir o sistema

1. Inicie `BarberTimeWeb.java` no IntelliJ.
2. Deixe a janela **Run** em execução.
3. Abra `http://localhost:8765` no navegador.

## Consultar o painel

O painel inicial apresenta dados gerais e a agenda. Os nomes, horários e indicadores são demonstrativos ou provenientes do arquivo salvo localmente.

## Cadastrar clientes

Na área de **Clientes**, informe nome e telefone e confirme. O sistema valida o tamanho dos campos e acrescenta o cliente ao cadastro.

## Criar agendamento

Abra **Novo agendamento**. Escolha cliente, barbeiro, serviço, data e horário no futuro e confirme. O sistema considera o tempo do serviço e bloqueia agendamentos sobrepostos para o mesmo barbeiro.

## Cancelar reserva

Na agenda, identifique o atendimento e use a opção de cancelar. Após cancelado, aquele período deixa de bloquear novos agendamentos.

## Salvar e recuperar

O salvamento acontece automaticamente. Para conferir: crie um cliente, pare o servidor no IntelliJ, inicie `BarberTimeWeb.java` de novo e atualize a página com `F5`. O registro deve permanecer.

## Dúvidas comuns

| Situação | O que conferir |
|---|---|
| “Não é possível acessar esse site” | O servidor está em execução? A porta é 8765? |
| Horário indisponível | O barbeiro tem outra reserva que se sobrepõe? |
| Dados não aparecem | Atualize a página; veja se a pasta de execução e o arquivo `data/barbertime.dat` são os mesmos |
| Erro de leitura de dados | Pare o servidor e preserve uma cópia do arquivo antes de tentar corrigir |

**Uso acadêmico:** o projeto não possui autenticação real e não deve armazenar dados sensíveis de clientes reais.
