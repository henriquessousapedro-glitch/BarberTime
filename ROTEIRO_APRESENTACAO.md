# BarberTime — Roteiro de apresentação (4–6 minutos)

**Aluno:** Pedro Henrique da Silva Sousa | **Engenharia de Software II — UNIFAN**

## 1. Abertura (30 s)

“Bom dia. Meu projeto é o BarberTime, um sistema de agendamento para barbearias. A proposta é organizar clientes, serviços, profissionais e horários em um único painel.”

## 2. Planejamento e protótipo (40 s)

“Primeiro organizei o projeto e o versionamento em Java e GitHub. Depois usei o Taiga para dividir o trabalho em tarefas e fiz no Figma um protótipo preto e dourado, que serviu de referência para a interface.”

## 3. Implementação (1 min)

“O back-end está em Java 21. A classe AgendamentoService concentra as regras de horário; o servidor web recebe os formulários; e a persistência salva clientes e reservas em arquivo local, para não perder tudo ao reiniciar.”

## 4. Demonstração ao vivo (1–2 min)

1. Abrir `BarberTimeWeb.java` e executar no IntelliJ;
2. No navegador, abrir `http://localhost:8765`;
3. Mostrar clientes e agenda;
4. Cadastrar um cliente de teste;
5. Criar um agendamento;
6. Tentar criar outro no mesmo horário/barbeiro (mostrar bloqueio);
7. Cancelar e, se houver tempo, mostrar que o horário é liberado;
8. Explicar que os registros persistem depois de reiniciar.

## 5. Testes e qualidade (50 s)

“Criei testes unitários e de integração com JUnit. Eles verificam regras de horário, cadastro, cancelamento, persistência e requisições HTTP. O relatório JaCoCo registrou 88% de cobertura de instruções e 84% de decisões, acima da meta do professor.”

**Resultado confirmado no JaCoCo enviado:** 88% de instruções e 84% de ramos. **Confirme no Maven** quantos dos 64 testes definidos executaram e passaram antes de citar o total em voz alta.

## 6. Dificuldades, soluções e encerramento (40 s)

“As principais dificuldades foram configurar a compilação, impedir sobreposição de horários, conectar a interface ao Java e garantir que os dados fossem salvos. Resolvi esses pontos separando responsabilidades e criando testes. Como próximos passos, seria interessante adicionar autenticação real e um banco de dados.”

## Perguntas rápidas do professor

- **O que é JUnit?** É uma ferramenta para testar automaticamente o comportamento do código Java.
- **O que é teste de integração?** É um teste que verifica componentes trabalhando juntos, como interface HTTP e serviço de agenda.
- **O que significa cobertura?** É a parte do código que realmente foi executada durante os testes.
- **Onde os dados são guardados?** No arquivo binário local `data/barbertime.dat`; não é um banco de dados SQL.
- **O que é refatoração?** Melhorar a organização interna sem alterar as funcionalidades esperadas.
