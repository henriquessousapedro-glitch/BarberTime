package br.com.barbertime.service;

import br.com.barbertime.model.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** Casos-limite da agenda e da recuperacao de registros. */
class AgendamentoServiceRevisaoTest {
    Cliente c = new Cliente(1L,"Ana","62999999999");
    Barbeiro b = new Barbeiro(1L,"Carlos","Corte");
    Servico s = new Servico(1L,"Corte",30,new BigDecimal("50.00"));
    LocalDateTime h = LocalDateTime.now().plusDays(30).withHour(10).withMinute(0).withSecond(0).withNano(0);
    @Test void impedeFimQueAvancaSobreReservaExistente() {
        var svc=new AgendamentoService(); svc.criar(c,b,s,h);
        assertTrue(svc.temConflito(b,h.minusMinutes(15),30));
        assertFalse(svc.temConflito(b,h.minusMinutes(30),30));
        assertFalse(svc.temConflito(new Barbeiro(2L,"Rafael","Barba"),h,30));
    }
    @Test void rejeitaBarbeiroSemId() {
        var svc=new AgendamentoService();
        assertThrows(IllegalArgumentException.class, ()->svc.criar(c,new Barbeiro(null,"Sem ID","Corte"),s,h));
        assertThrows(IllegalArgumentException.class, ()->svc.temConflito(new Barbeiro(null,"Sem ID","Corte"),h,30));
    }
    @Test void rejeitaParametrosNulosEDuracaoInvalida() {
        var svc=new AgendamentoService();
        assertThrows(NullPointerException.class, ()->svc.criar(null,b,s,h));
        assertThrows(NullPointerException.class, ()->svc.criar(c,null,s,h));
        assertThrows(NullPointerException.class, ()->svc.criar(c,b,null,h));
        assertThrows(NullPointerException.class, ()->svc.criar(c,b,s,null));
        assertThrows(NullPointerException.class, ()->svc.temConflito(null,h,30));
        assertThrows(NullPointerException.class, ()->svc.temConflito(b,null,30));
        assertThrows(IllegalArgumentException.class, ()->svc.temConflito(b,h,0));
    }
    @Test void naoCancelaAgendamentoConcluido() {
        var svc=new AgendamentoService();
        var a=svc.criar(c,b,s,h); a.setStatus(StatusAgendamento.CONCLUIDO);
        assertFalse(svc.cancelar(a.getId()));
    }
    @Test void restauraNumeracaoSemRepetirIds() {
        var svc=new AgendamentoService();
        var a=new Agendamento(19L,h,StatusAgendamento.AGENDADO,c,b,s);
        svc.restaurar(List.of(a));
        assertEquals(20L,svc.criar(c,b,s,h.plusMinutes(30)).getId());
        assertEquals(2,svc.listar().size());
    }
    @Test void rejeitaRegistrosComIdsRepetidos() {
        var svc=new AgendamentoService();
        var a=new Agendamento(9L,h,StatusAgendamento.AGENDADO,c,b,s);
        var z=new Agendamento(9L,h.plusHours(1),StatusAgendamento.AGENDADO,c,b,s);
        assertThrows(IllegalArgumentException.class,()->svc.restaurar(List.of(a,z)));
    }
    @Test void rejeitaRegistrosIncompletos() {
        var svc=new AgendamentoService();
        assertThrows(NullPointerException.class,()->svc.restaurar(null));
        assertThrows(IllegalArgumentException.class,()->svc.restaurar(List.of(new Agendamento())));
        assertThrows(IllegalArgumentException.class,()->svc.restaurar(List.of(new Agendamento(0L,h,StatusAgendamento.AGENDADO,c,b,s))));
    }
    @Test void listaNaoPodeSerAlteradaExternamente() {
        var svc=new AgendamentoService(); svc.criar(c,b,s,h);
        assertThrows(UnsupportedOperationException.class, ()->svc.listar().clear());
    }
}
