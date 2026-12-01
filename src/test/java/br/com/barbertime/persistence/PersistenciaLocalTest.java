package br.com.barbertime.persistence;

import br.com.barbertime.model.Agendamento;
import br.com.barbertime.model.Barbeiro;
import br.com.barbertime.model.Cliente;
import br.com.barbertime.model.Servico;
import br.com.barbertime.model.StatusAgendamento;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PersistenciaLocalTest {
    @TempDir Path pasta;

    @Test
    void guardaClientesEAgendamentosAposReabrir() throws Exception {
        PersistenciaLocal armazenamento = new PersistenciaLocal(pasta.resolve("data/barbertime.dat"));
        Cliente cliente = new Cliente(7L, "Ana", "62999999999");
        Barbeiro barbeiro = new Barbeiro(2L, "Carlos", "Corte");
        Servico servico = new Servico(3L, "Corte masculino", 30, new BigDecimal("50.00"));
        Agendamento marcado = new Agendamento(11L, LocalDateTime.of(2030, 5, 10, 9, 0),
                StatusAgendamento.AGENDADO, cliente, barbeiro, servico);
        armazenamento.salvar(List.of(cliente), List.of(marcado));

        PersistenciaLocal.Estado lido = new PersistenciaLocal(pasta.resolve("data/barbertime.dat"))
                .carregar(List.of(barbeiro), List.of(servico));

        assertEquals(1, lido.clientes().size());
        assertEquals("Ana", lido.clientes().getFirst().getNome());
        assertEquals(11L, lido.agendamentos().getFirst().getId());
        assertEquals(7L, lido.agendamentos().getFirst().getCliente().getId());
    }

    @Test
    void mantemCancelamentoAposReiniciar() throws Exception {
        PersistenciaLocal armazenamento = new PersistenciaLocal(pasta.resolve("barbertime.dat"));
        Cliente cliente = new Cliente(1L, "Pedro", "62911111111");
        Barbeiro barbeiro = new Barbeiro(1L, "Carlos", "Corte");
        Servico servico = new Servico(1L, "Corte", 30, new BigDecimal("40.00"));
        armazenamento.salvar(List.of(cliente), List.of(new Agendamento(2L,
                LocalDateTime.of(2030, 1, 1, 10, 0), StatusAgendamento.CANCELADO,
                cliente, barbeiro, servico)));

        var lido = armazenamento.carregar(List.of(barbeiro), List.of(servico));
        assertEquals(StatusAgendamento.CANCELADO, lido.agendamentos().getFirst().getStatus());
    }
}