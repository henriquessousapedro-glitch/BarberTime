package br.com.barbertime.web;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Testes HTTP reais com porta aleatoria e arquivo de dados temporario. */
class BarberTimeWebIntegracaoTest {
    @TempDir Path pasta;
    HttpServer servidor;
    String url;
    final HttpClient navegador = HttpClient.newHttpClient();

    @BeforeEach
    void iniciar() throws Exception {
        servidor = BarberTimeWeb.iniciarServidor(pasta.resolve("dados.dat"), 0);
        url = "http://127.0.0.1:" + servidor.getAddress().getPort();
    }

    @AfterEach
    void parar() {
        if (servidor != null) servidor.stop(0);
    }

    HttpResponse<String> pedir(String caminho) throws Exception {
        return navegador.send(HttpRequest.newBuilder(URI.create(url + caminho)).GET().build(), HttpResponse.BodyHandlers.ofString());
    }
    HttpResponse<String> enviar(String caminho, String metodo, String corpo, boolean form) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create(url + caminho));
        if (form) builder.header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
        return navegador.send(builder.method(metodo, HttpRequest.BodyPublishers.ofString(corpo)).build(), HttpResponse.BodyHandlers.ofString());
    }
    String form(Map<String, String> campos) {
        var partes = new java.util.ArrayList<String>();
        campos.forEach((chave, valor) -> partes.add(URLEncoder.encode(chave, StandardCharsets.UTF_8) + "=" + URLEncoder.encode(valor, StandardCharsets.UTF_8)));
        return String.join("&", partes);
    }
    static Map<String, String> m(String... pares) {
        Map<String, String> resultado = new LinkedHashMap<>();
        for (int i = 0; i < pares.length; i += 2) resultado.put(pares[i], pares[i+1]);
        return resultado;
    }
    String hora() { return LocalDate.now().plusDays(15).atTime(16, 0).toString(); }
    String reserva(String cliente, String barbeiro, String servico, String dataHora) {
        return form(m("cliente",cliente,"barbeiro",barbeiro,"servico",servico,"dataHora",dataHora));
    }

    @Test void abrePaginaInicial() throws Exception {
        var r = pedir("/"); assertEquals(200, r.statusCode());
        assertTrue(r.headers().firstValue("Content-Type").orElse("").contains("text/html"));
        assertTrue(r.body().contains("BarberTime"));
    }
    @Test void abreIndexHtml() throws Exception { assertEquals(200, pedir("/index.html").statusCode()); }
    @Test void faviconNaoInterrompeServidor() throws Exception { assertEquals(204, pedir("/favicon.ico").statusCode()); }
    @Test void paginaInexistenteRetorna404() throws Exception { assertEquals(404, pedir("/nao-existe").statusCode()); }
    @Test void paginaNaoAceitaPost() throws Exception { assertEquals(405, enviar("/", "POST", "", true).statusCode()); }
    @Test void consultaCatalogosEAcompanhamentos() throws Exception {
        var r = pedir("/api/dados"); assertEquals(200, r.statusCode());
        assertTrue(r.body().contains("\"clientes\""));
        assertTrue(r.body().contains("\"barbeiros\""));
        assertTrue(r.body().contains("\"servicos\""));
        assertTrue(r.body().contains("\"agendamentos\""));
        assertTrue(r.body().contains("Carlos Mendes"));
    }
    @Test void dadosSoAceitaGet() throws Exception { assertEquals(405, enviar("/api/dados","POST","",true).statusCode()); }
    @Test void cadastraCliente() throws Exception {
        var r = enviar("/api/clientes","POST", form(m("nome","Maria Silva","telefone","62988887777")), true);
        assertEquals(201, r.statusCode()); assertTrue(pedir("/api/dados").body().contains("Maria Silva"));
    }
    @Test void escapeDeAspasECaracteresNaResposta() throws Exception {
        var r = enviar("/api/clientes","POST", form(m("nome","Ana \"Lua\"\\X","telefone","62987654321")), true);
        assertEquals(201, r.statusCode());
        assertTrue(pedir("/api/dados").body().contains("Ana \\\"Lua\\\"\\\\X"));
    }
    @Test void bloqueiaNomeCurto() throws Exception {
        assertEquals(400, enviar("/api/clientes","POST",form(m("nome","X","telefone","62911111111")),true).statusCode());
    }
    @Test void bloqueiaTelefoneCurto() throws Exception {
        assertEquals(400, enviar("/api/clientes","POST",form(m("nome","Ana","telefone","123")),true).statusCode());
    }
    @Test void bloqueiaNomeVazio() throws Exception {
        assertEquals(400, enviar("/api/clientes","POST",form(m("nome"," ","telefone","62911111111")),true).statusCode());
    }
    @Test void bloqueiaCampoAusente() throws Exception {
        assertEquals(400, enviar("/api/clientes","POST",form(m("nome","Ana")),true).statusCode());
    }
    @Test void rejeitaFormularioSemContentType() throws Exception {
        assertEquals(400, enviar("/api/clientes","POST","nome=Ana&telefone=62933333333",false).statusCode());
    }
    @Test void rejeitaFormularioMuitoGrande() throws Exception {
        assertEquals(400, enviar("/api/clientes","POST","nome="+"A".repeat(8200),true).statusCode());
    }
    @Test void clienteSoAceitaPost() throws Exception { assertEquals(405, pedir("/api/clientes").statusCode()); }
    @Test void criaAgendamentoValido() throws Exception {
        var r = enviar("/api/agendamentos","POST",reserva("1","1","1",hora()),true);
        assertEquals(201,r.statusCode()); assertTrue(r.body().contains("Agendamento confirmado"));
        assertTrue(pedir("/api/dados").body().contains(hora()));
    }
    @Test void bloqueiaConflitoDeAgenda() throws Exception {
        assertEquals(201, enviar("/api/agendamentos","POST",reserva("1","1","1",hora()),true).statusCode());
        var r = enviar("/api/agendamentos","POST",reserva("2","1","1",hora()),true);
        assertEquals(400,r.statusCode()); assertTrue(r.body().contains("indisponivel"));
    }
    @Test void aceitaOutroBarbeiroMesmoHorario() throws Exception {
        assertEquals(201, enviar("/api/agendamentos","POST",reserva("1","1","1",hora()),true).statusCode());
        assertEquals(201, enviar("/api/agendamentos","POST",reserva("2","2","1",hora()),true).statusCode());
    }
    @Test void rejeitaClienteInexistente() throws Exception {
        assertEquals(400, enviar("/api/agendamentos","POST",reserva("987","1","1",hora()),true).statusCode());
    }
    @Test void rejeitaBarbeiroInexistente() throws Exception {
        assertEquals(400, enviar("/api/agendamentos","POST",reserva("1","987","1",hora()),true).statusCode());
    }
    @Test void rejeitaServicoInexistente() throws Exception {
        assertEquals(400, enviar("/api/agendamentos","POST",reserva("1","1","987",hora()),true).statusCode());
    }
    @Test void rejeitaIdNaoNumerico() throws Exception {
        assertEquals(400, enviar("/api/agendamentos","POST",reserva("abc","1","1",hora()),true).statusCode());
    }
    @Test void rejeitaHorarioInvalido() throws Exception {
        assertEquals(400, enviar("/api/agendamentos","POST",reserva("1","1","1","amanha"),true).statusCode());
    }
    @Test void rejeitaHorarioNoPassado() throws Exception {
        String ontem=LocalDate.now().minusDays(1).atTime(16,0).toString();
        assertEquals(400, enviar("/api/agendamentos","POST",reserva("1","1","1",ontem),true).statusCode());
    }
    @Test void rejeitaHorarioAusente() throws Exception {
        assertEquals(400, enviar("/api/agendamentos","POST",form(m("cliente","1","barbeiro","1","servico","1")),true).statusCode());
    }
    @Test void agendamentoSoAceitaPost() throws Exception { assertEquals(405, pedir("/api/agendamentos").statusCode()); }
    @Test void cancelaReservaELiberaHorario() throws Exception {
        var criado = enviar("/api/agendamentos","POST",reserva("1","1","1",hora()),true);
        assertEquals(201, criado.statusCode());
        String id = criado.body().replaceAll(".*\\\"id\\\":(\\d+).*", "$1");
        var cancelado = enviar("/api/cancelar","POST",form(m("id",id)),true);
        assertEquals(200, cancelado.statusCode());
        assertTrue(pedir("/api/dados").body().contains("CANCELADO"));
        assertEquals(201, enviar("/api/agendamentos","POST",reserva("2","1","1",hora()),true).statusCode());
    }
    @Test void naoCancelaDuasVezes() throws Exception {
        var r = enviar("/api/agendamentos","POST",reserva("1","1","1",hora()),true);
        String id = r.body().replaceAll(".*\\\"id\\\":(\\d+).*", "$1");
        assertEquals(200,enviar("/api/cancelar","POST",form(m("id",id)),true).statusCode());
        assertEquals(400,enviar("/api/cancelar","POST",form(m("id",id)),true).statusCode());
    }
    @Test void rejeitaCancelamentoInexistente() throws Exception {
        assertEquals(400,enviar("/api/cancelar","POST",form(m("id","99999")),true).statusCode());
    }
    @Test void rejeitaCancelamentoComIdInvalido() throws Exception {
        assertEquals(400,enviar("/api/cancelar","POST",form(m("id","xyz")),true).statusCode());
    }
    @Test void cancelarSoAceitaPost() throws Exception { assertEquals(405, pedir("/api/cancelar").statusCode()); }
    @Test void clienteEAgendamentoPersistemDepoisDeReiniciar() throws Exception {
        assertEquals(201, enviar("/api/clientes","POST",form(m("nome","Nikola Tesla","telefone","62999999999")),true).statusCode());
        assertEquals(201, enviar("/api/agendamentos","POST",reserva("4","3","4",hora()),true).statusCode());
        servidor.stop(0);
        servidor = BarberTimeWeb.iniciarServidor(pasta.resolve("dados.dat"),0);
        url = "http://127.0.0.1:" + servidor.getAddress().getPort();
        var dados = pedir("/api/dados");
        assertEquals(200,dados.statusCode());
        assertTrue(dados.body().contains("Nikola Tesla"));
        assertTrue(dados.body().contains(hora()));
    }
    @Test void naoIniciaComArquivoCorrompido() throws Exception {
        servidor.stop(0); servidor=null;
        Files.writeString(pasta.resolve("dados.dat"), "arquivo invalido");
        assertThrows(java.io.IOException.class, () -> BarberTimeWeb.iniciarServidor(pasta.resolve("dados.dat"),0));
    }
}
