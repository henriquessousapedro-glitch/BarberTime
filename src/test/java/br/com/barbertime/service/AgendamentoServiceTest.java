package br.com.barbertime.service;

import br.com.barbertime.model.Barbeiro;
import br.com.barbertime.model.Cliente;
import br.com.barbertime.model.Servico;
import br.com.barbertime.model.StatusAgendamento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AgendamentoServiceTest {
    private AgendamentoService agenda;
    private Cliente cliente;
    private Barbeiro barbeiro;
    private Servico corte;
    private LocalDateTime horario;

    @BeforeEach
    void preparar() {
        agenda = new AgendamentoService();
        cliente = new Cliente(1L, "Joao", "62999990000");
        barbeiro = new Barbeiro(1L, "Carlos", "Cortes");
        corte = new Servico(1L, "Corte", 30, new BigDecimal("50.00"));
        horario = LocalDate.now().plusDays(1).atTime(9, 0);
    }

    @Test
    void criaAgendamentoValido() {
        var criado = agenda.criar(cliente, barbeiro, corte, horario);
        assertEquals(StatusAgendamento.AGENDADO, criado.getStatus());
        assertEquals(1, agenda.listar().size());
    }

    @Test
    void impedeDoisAgendamentosSobrepostos() {
        agenda.criar(cliente, barbeiro, corte, horario);
        assertThrows(IllegalArgumentException.class, () ->
                agenda.criar(cliente, barbeiro, corte, horario.plusMinutes(15)));
    }

    @Test
    void permiteReservaLogoAposOutra() {
        agenda.criar(cliente, barbeiro, corte, horario);
        assertDoesNotThrow(() ->
                agenda.criar(cliente, barbeiro, corte, horario.plusMinutes(30)));
    }

    @Test
    void permiteBarbeirosDiferentesNoMesmoHorario() {
        agenda.criar(cliente, barbeiro, corte, horario);
        var outroBarbeiro = new Barbeiro(2L, "Rafael", "Barba");
        assertDoesNotThrow(() -> agenda.criar(cliente, outroBarbeiro, corte, horario));
    }

    @Test
    void cancelarLiberaHorario() {
        var criado = agenda.criar(cliente, barbeiro, corte, horario);
        assertTrue(agenda.cancelar(criado.getId()));
        assertEquals(StatusAgendamento.CANCELADO, criado.getStatus());
        assertDoesNotThrow(() -> agenda.criar(cliente, barbeiro, corte, horario));
    }

    @Test
    void rejeitaDataNoPassado() {
        assertThrows(IllegalArgumentException.class, () ->
                agenda.criar(cliente, barbeiro, corte, LocalDate.now().minusDays(1).atTime(9, 0)));
    }

    @Test
    void rejeitaDuracaoInvalida() {
        var servicoInvalido = new Servico(3L, "Sem duracao", 0, BigDecimal.ZERO);
        assertThrows(IllegalArgumentException.class, () ->
                agenda.criar(cliente, barbeiro, servicoInvalido, horario));
    }

    @Test
    void naoCancelaDuasVezes() {
        var criado = agenda.criar(cliente, barbeiro, corte, horario);
        assertTrue(agenda.cancelar(criado.getId()));
        assertFalse(agenda.cancelar(criado.getId()));
        assertFalse(agenda.cancelar(999));
    }
}
