package br.com.barbertime.persistence;

import br.com.barbertime.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.DataOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** Casos-limite de leitura e gravacao do arquivo local. */
class PersistenciaLocalRevisaoTest {
    @TempDir Path pasta;
    @Test void arquivoVazioComListasVazias() throws Exception {
        var p=new PersistenciaLocal(pasta.resolve("dados.dat"));
        assertFalse(p.existe()); p.salvar(List.of(),List.of());
        assertTrue(p.existe());
        var estado=p.carregar(List.of(),List.of());
        assertTrue(estado.clientes().isEmpty()); assertTrue(estado.agendamentos().isEmpty());
    }
    @Test void rejeitaArquivoComVersaoErrada() throws Exception {
        Path a=pasta.resolve("versao.dat");
        try(var o=new DataOutputStream(Files.newOutputStream(a))) {o.writeUTF("VERSAO-DESCONHECIDA");}
        assertThrows(IOException.class,()->new PersistenciaLocal(a).carregar(List.of(),List.of()));
    }
    @Test void rejeitaQuantidadeNegativa() throws Exception {
        Path a=pasta.resolve("negativo.dat");
        try(var o=new DataOutputStream(Files.newOutputStream(a))) {o.writeUTF("BARBERTIME-01");o.writeInt(-1);}
        assertThrows(IOException.class,()->new PersistenciaLocal(a).carregar(List.of(),List.of()));
    }
    @Test void rejeitaQuantidadeExagerada() throws Exception {
        Path a=pasta.resolve("muitos.dat");
        try(var o=new DataOutputStream(Files.newOutputStream(a))) {o.writeUTF("BARBERTIME-01");o.writeInt(100_001);}
        assertThrows(IOException.class,()->new PersistenciaLocal(a).carregar(List.of(),List.of()));
    }
    @Test void rejeitaBytesExtrasAposRegistros() throws Exception {
        Path a=pasta.resolve("extra.dat");
        try(var o=new DataOutputStream(Files.newOutputStream(a))) {
            o.writeUTF("BARBERTIME-01"); o.writeInt(0); o.writeInt(0); o.writeByte(1);
        }
        assertThrows(IOException.class,()->new PersistenciaLocal(a).carregar(List.of(),List.of()));
    }
    @Test void rejeitaReferenciaInexistenteNoCatalogo() throws Exception {
        Cliente c=new Cliente(1L,"Ana","62999999999");
        Barbeiro b=new Barbeiro(1L,"Carlos","Cortes");
        Servico s=new Servico(1L,"Corte",30,new BigDecimal("50.00"));
        var a=new Agendamento(1L,LocalDateTime.of(2030,1,1,9,0),StatusAgendamento.AGENDADO,c,b,s);
        var p=new PersistenciaLocal(pasta.resolve("ref.dat"));p.salvar(List.of(c),List.of(a));
        assertThrows(IOException.class,()->p.carregar(List.of(),List.of(s)));
    }
    @Test void arquivoAusenteGeraErroDeLeitura() {
        var p=new PersistenciaLocal(pasta.resolve("ausente.dat"));
        assertThrows(IOException.class,()->p.carregar(List.of(),List.of()));
    }
}
