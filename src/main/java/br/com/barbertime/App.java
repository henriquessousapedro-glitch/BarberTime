package br.com.barbertime;

import br.com.barbertime.model.Agendamento;
import br.com.barbertime.model.Barbeiro;
import br.com.barbertime.model.Cliente;
import br.com.barbertime.model.Servico;
import br.com.barbertime.service.AgendamentoService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Demonstracao simples das regras de agenda do BarberTime. */
public class App {
    public static void main(String[] args) {
        AgendamentoService agenda = new AgendamentoService();
        Barbeiro carlos = new Barbeiro(1L, "Carlos", "Corte masculino");
        Cliente joao = new Cliente(1L, "Joao", "62999990000");
        Cliente pedro = new Cliente(2L, "Pedro", "62988880000");
        Servico corte = new Servico(1L, "Corte masculino", 30, new BigDecimal("50.00"));
        LocalDateTime noveHoras = LocalDate.now().plusDays(1).atTime(9, 0);

        System.out.println("=== BARBERTIME | AGENDA INTELIGENTE ===");
        Agendamento primeiro = agenda.criar(joao, carlos, corte, noveHoras);
        System.out.println("OK: Joao agendado as 09:00");

        try {
            agenda.criar(pedro, carlos, corte, noveHoras.plusMinutes(15));
        } catch (IllegalArgumentException e) {
            System.out.println("BLOQUEADO: " + e.getMessage());
        }

        agenda.criar(pedro, carlos, corte, noveHoras.plusMinutes(30));
        System.out.println("OK: Pedro agendado as 09:30");
        System.out.println("\n=== AGENDA ===");
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        for (Agendamento item : agenda.listar()) {
            System.out.printf("#%d | %s | %s | %s%n",
                    item.getId(), item.getDataHora().format(formato),
                    item.getCliente().getNome(), item.getStatus());
        }

        agenda.cancelar(primeiro.getId());
        System.out.println("\nReserva de Joao cancelada; horario liberado.");
        agenda.criar(joao, carlos, corte, noveHoras);
        System.out.println("OK: Joao agendado novamente as 09:00");
    }
}
