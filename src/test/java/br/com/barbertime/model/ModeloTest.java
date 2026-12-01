package br.com.barbertime.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

/** Exercita construtores, consultas e alteracoes das classes de dominio. */
class ModeloTest {
    @Test void clienteConstrutoresEPropriedades() {
        Cliente c = new Cliente(); c.setId(12L); c.setNome("Maria"); c.setTelefone("62999999999");
        assertEquals(12L, c.getId()); assertEquals("Maria",c.getNome()); assertEquals("62999999999",c.getTelefone());
        Cliente outro = new Cliente(13L,"Pedro","62911112222"); assertEquals(13L,outro.getId());
    }
    @Test void barbeiroConstrutoresEPropriedades() {
        Barbeiro b = new Barbeiro(); b.setId(4L); b.setNome("Carlos"); b.setEspecialidade("Corte");
        assertEquals(4L,b.getId()); assertEquals("Carlos",b.getNome()); assertEquals("Corte",b.getEspecialidade());
        Barbeiro outro = new Barbeiro(5L,"Rafael","Barba"); assertEquals("Rafael",outro.getNome());
    }
    @Test void servicoConstrutoresEPropriedades() {
        Servico s = new Servico(); s.setId(2L); s.setNome("Corte"); s.setDuracaoMinutos(30); s.setPreco(new BigDecimal("50.00"));
        assertEquals(2L,s.getId()); assertEquals("Corte",s.getNome()); assertEquals(30,s.getDuracaoMinutos());
        assertEquals(new BigDecimal("50.00"),s.getPreco());
        Servico outro = new Servico(3L,"Barba",20,new BigDecimal("35.00")); assertEquals(20,outro.getDuracaoMinutos());
    }
    @Test void agendamentoConstrutoresEPropriedades() {
        Cliente c = new Cliente(1L,"Ana","62988888888");
        Barbeiro b = new Barbeiro(1L,"Carlos","Corte");
        Servico s = new Servico(1L,"Corte",30,new BigDecimal("50.00"));
        LocalDateTime quando = LocalDateTime.of(2030,5,5,9,30);
        Agendamento a = new Agendamento();
        a.setId(9L); a.setDataHora(quando); a.setStatus(StatusAgendamento.CONFIRMADO);
        a.setCliente(c); a.setBarbeiro(b); a.setServico(s);
        assertEquals(9L,a.getId()); assertEquals(quando,a.getDataHora());
        assertEquals(StatusAgendamento.CONFIRMADO,a.getStatus());
        assertSame(c,a.getCliente()); assertSame(b,a.getBarbeiro()); assertSame(s,a.getServico());
        Agendamento outro = new Agendamento(8L,quando,StatusAgendamento.AGENDADO,c,b,s);
        assertEquals(8L,outro.getId());
    }
    @Test void estadosDisponiveis() {
        assertEquals(4,StatusAgendamento.values().length);
        assertEquals(StatusAgendamento.CANCELADO,StatusAgendamento.valueOf("CANCELADO"));
    }
}
