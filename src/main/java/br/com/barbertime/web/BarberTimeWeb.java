package br.com.barbertime.web;

import br.com.barbertime.model.Agendamento;
import br.com.barbertime.model.Barbeiro;
import br.com.barbertime.model.Cliente;
import br.com.barbertime.model.Servico;
import br.com.barbertime.model.StatusAgendamento;
import br.com.barbertime.service.AgendamentoService;
import br.com.barbertime.persistence.PersistenciaLocal;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Interface web local para demonstrar as regras de negocio do BarberTime.
 * Os dados sao armazenados em arquivo local e recuperados ao reiniciar.
 * O servidor aceita conexoes SOMENTE do proprio computador (127.0.0.1).
 */
public final class BarberTimeWeb {
    private static final int PORTA = Integer.getInteger("barbertime.port", 8765);
    private final AgendamentoService agenda = new AgendamentoService();
    private final PersistenciaLocal persistencia;
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Barbeiro> barbeiros = new ArrayList<>();
    private final List<Servico> servicos = new ArrayList<>();
    private long proximoClienteId = 1;

    private BarberTimeWeb(Path arquivo) throws IOException {
        persistencia = new PersistenciaLocal(arquivo);
        carregarDadosDeExemplo();
        if (persistencia.existe()) {
            PersistenciaLocal.Estado estado = persistencia.carregar(barbeiros, servicos);
            // Substitui registros de exemplo pelos que foram salvos anteriormente.
            clientes.clear();
            clientes.addAll(estado.clientes());
            agenda.restaurar(estado.agendamentos());
            proximoClienteId = clientes.stream().mapToLong(c -> c.getId()).max().orElse(0L) + 1;
        } else {
            salvarEstado();
        }
    }

    private void salvarEstado() throws IOException {
        persistencia.salvar(clientes, agenda.listar());
    }

    public static void main(String[] args) throws IOException {
        HttpServer servidor = iniciarServidor(Path.of("data", "barbertime.dat"), PORTA);
        System.out.println("=====================================================");
        System.out.println("  BARBERTIME | Interface web em execucao");
        System.out.println("  Abra no navegador: http://localhost:" + PORTA);
        System.out.println("  Dados salvos em: " + Path.of("data", "barbertime.dat").toAbsolutePath());
        System.out.println("  Para encerrar, clique no botao Stop do IntelliJ.");
        System.out.println("=====================================================");
    }

    /** Inicia o servidor em uma porta especifica; porta 0 e reservada a testes isolados. */
    public static HttpServer iniciarServidor(Path arquivo, int porta) throws IOException {
        BarberTimeWeb app = new BarberTimeWeb(arquivo);
        HttpServer servidor = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), porta), 0);
        servidor.createContext("/api/dados", app::dados);
        servidor.createContext("/api/agendamentos", app::criarAgendamento);
        servidor.createContext("/api/cancelar", app::cancelar);
        servidor.createContext("/api/clientes", app::cadastrarCliente);
        servidor.createContext("/", app::pagina);
        // Executor padrao: suficiente para a demonstracao local e simples de encerrar em testes.
        servidor.start();
        return servidor;
    }

    private void carregarDadosDeExemplo() {
        clientes.add(new Cliente(proximoClienteId++, "Joao Silva", "(62) 99911-2222"));
        clientes.add(new Cliente(proximoClienteId++, "Pedro Henrique", "(62) 98888-1234"));
        clientes.add(new Cliente(proximoClienteId++, "Lucas Oliveira", "(62) 97777-4567"));
        barbeiros.add(new Barbeiro(1L, "Carlos Mendes", "Cortes modernos"));
        barbeiros.add(new Barbeiro(2L, "Rafael Costa", "Barba e degradê"));
        barbeiros.add(new Barbeiro(3L, "Thiago Alves", "Cortes classicos"));
        servicos.add(new Servico(1L, "Corte masculino", 30, new BigDecimal("50.00")));
        servicos.add(new Servico(2L, "Barba completa", 20, new BigDecimal("35.00")));
        servicos.add(new Servico(3L, "Corte + barba", 50, new BigDecimal("75.00")));
        servicos.add(new Servico(4L, "Acabamento", 15, new BigDecimal("25.00")));

        LocalDate amanha = LocalDate.now().plusDays(1);
        agenda.criar(clientes.get(0), barbeiros.get(0), servicos.get(0), amanha.atTime(9, 0));
        agenda.criar(clientes.get(1), barbeiros.get(2), servicos.get(2), amanha.atTime(10, 0));
        agenda.criar(clientes.get(2), barbeiros.get(1), servicos.get(1), amanha.atTime(11, 0));
        agenda.criar(clientes.get(0), barbeiros.get(1), servicos.get(3), amanha.atTime(14, 0));
    }

    private void pagina(HttpExchange ex) throws IOException {
        if (!ex.getRequestMethod().equals("GET")) { erro(ex, 405, "Metodo nao permitido"); return; }
        String path = ex.getRequestURI().getPath();
        if (path.equals("/favicon.ico")) { ex.sendResponseHeaders(204, -1); ex.close(); return; }
        if (!(path.equals("/") || path.equals("/index.html"))) { erro(ex, 404, "Pagina nao encontrada"); return; }
        try (InputStream html = BarberTimeWeb.class.getResourceAsStream("/barbertime/index.html")) {
            if (html == null) { erro(ex, 500, "index.html nao encontrado em src/main/resources/barbertime"); return; }
            enviar(ex, 200, "text/html; charset=utf-8", html.readAllBytes());
        }
    }

    private synchronized void dados(HttpExchange ex) throws IOException {
        if (!ex.getRequestMethod().equals("GET")) { erro(ex, 405, "Metodo nao permitido"); return; }
        StringBuilder json = new StringBuilder(4096).append('{');
        json.append("\"clientes\":[");
        for (int i = 0; i < clientes.size(); i++) {
            if (i > 0) json.append(',');
            Cliente c = clientes.get(i);
            json.append("{\"id\":").append(c.getId()).append(",\"nome\":").append(aspas(c.getNome()))
                .append(",\"telefone\":").append(aspas(c.getTelefone())).append('}');
        }
        json.append("],\"barbeiros\":[");
        for (int i = 0; i < barbeiros.size(); i++) {
            if (i > 0) json.append(',');
            Barbeiro b = barbeiros.get(i);
            json.append("{\"id\":").append(b.getId()).append(",\"nome\":").append(aspas(b.getNome()))
                .append(",\"especialidade\":").append(aspas(b.getEspecialidade())).append('}');
        }
        json.append("],\"servicos\":[");
        for (int i = 0; i < servicos.size(); i++) {
            if (i > 0) json.append(',');
            Servico s = servicos.get(i);
            json.append("{\"id\":").append(s.getId()).append(",\"nome\":").append(aspas(s.getNome()))
                .append(",\"duracao\":").append(s.getDuracaoMinutos())
                .append(",\"preco\":").append(s.getPreco().toPlainString()).append('}');
        }
        json.append("],\"agendamentos\":[");
        List<Agendamento> lista = agenda.listar().stream()
                .sorted((a,b) -> a.getDataHora().compareTo(b.getDataHora())).toList();
        for (int i = 0; i < lista.size(); i++) {
            if (i > 0) json.append(',');
            Agendamento a = lista.get(i);
            json.append("{\"id\":").append(a.getId()).append(",\"dataHora\":").append(aspas(a.getDataHora().toString()))
                .append(",\"cliente\":").append(aspas(a.getCliente().getNome()))
                .append(",\"barbeiro\":").append(aspas(a.getBarbeiro().getNome()))
                .append(",\"servico\":").append(aspas(a.getServico().getNome()))
                .append(",\"preco\":").append(a.getServico().getPreco().toPlainString())
                .append(",\"status\":").append(aspas(a.getStatus().name())).append('}');
        }
        json.append("]}");
        json(ex, 200, json.toString());
    }

    private synchronized void criarAgendamento(HttpExchange ex) throws IOException {
        if (!ex.getRequestMethod().equals("POST")) { erro(ex, 405, "Metodo nao permitido"); return; }
        try {
            Map<String,String> f = formulario(ex);
            Cliente c = procurarCliente(id(f, "cliente"));
            Barbeiro b = procurarBarbeiro(id(f, "barbeiro"));
            Servico s = procurarServico(id(f, "servico"));
            LocalDateTime inicio = LocalDateTime.parse(obrigatorio(f, "dataHora"));
            if (c == null || b == null || s == null) { throw new IllegalArgumentException("Selecione cliente, barbeiro e servico validos"); }
            Agendamento novo = agenda.criar(c, b, s, inicio);
            salvarEstado();
            json(ex, 201, "{\"ok\":true,\"mensagem\":\"Agendamento confirmado!\",\"id\":" + novo.getId() + "}");
        } catch (IllegalArgumentException | DateTimeParseException e) {
            erro(ex, 400, e.getMessage() == null ? "Dados invalidos" : e.getMessage());
        }
    }

    private synchronized void cancelar(HttpExchange ex) throws IOException {
        if (!ex.getRequestMethod().equals("POST")) { erro(ex, 405, "Metodo nao permitido"); return; }
        try {
            long id = id(formulario(ex), "id");
            if (!agenda.cancelar(id)) { erro(ex, 400, "Reserva nao encontrada ou ja finalizada"); return; }
            salvarEstado();
            json(ex, 200, "{\"ok\":true,\"mensagem\":\"Reserva cancelada. Horario liberado!\"}");
        } catch (IllegalArgumentException e) { erro(ex, 400, e.getMessage()); }
    }

    private synchronized void cadastrarCliente(HttpExchange ex) throws IOException {
        if (!ex.getRequestMethod().equals("POST")) { erro(ex, 405, "Metodo nao permitido"); return; }
        try {
            Map<String,String> f = formulario(ex);
            String nome = obrigatorio(f, "nome").trim();
            String telefone = obrigatorio(f, "telefone").trim();
            if (nome.length() < 2 || nome.length() > 80 || telefone.length() < 8 || telefone.length() > 25) {
                throw new IllegalArgumentException("Informe nome (2 a 80 caracteres) e telefone (8 a 25 caracteres)");
            }
            Cliente novo = new Cliente(proximoClienteId++, nome, telefone);
            clientes.add(novo);
            salvarEstado();
            json(ex, 201, "{\"ok\":true,\"mensagem\":\"Cliente cadastrado com sucesso!\"}");
        } catch (IllegalArgumentException e) { erro(ex, 400, e.getMessage()); }
    }

    private static Map<String,String> formulario(HttpExchange ex) throws IOException {
        String tipo = ex.getRequestHeaders().getFirst("Content-Type");
        if (tipo == null || !tipo.toLowerCase().startsWith("application/x-www-form-urlencoded")) {
            throw new IllegalArgumentException("Formulario invalido");
        }
        byte[] bytes = ex.getRequestBody().readNBytes(8193);
        if (bytes.length > 8192) throw new IllegalArgumentException("Formulario muito grande");
        String texto = new String(bytes, StandardCharsets.UTF_8);
        Map<String,String> valores = new LinkedHashMap<>();
        if (!texto.isEmpty()) for (String p : texto.split("&")) {
            String[] item = p.split("=", 2);
            String chave = URLDecoder.decode(item[0], StandardCharsets.UTF_8);
            String valor = URLDecoder.decode(item.length == 2 ? item[1] : "", StandardCharsets.UTF_8);
            valores.put(chave, valor);
        }
        return valores;
    }

    private static String obrigatorio(Map<String,String> f, String chave) {
        String valor = f.get(chave);
        if (valor == null || valor.isBlank()) throw new IllegalArgumentException("Campo obrigatorio: " + chave);
        return valor;
    }
    private static long id(Map<String,String> f, String chave) {
        try { return Long.parseLong(obrigatorio(f, chave)); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("ID invalido: " + chave); }
    }
    private Cliente procurarCliente(long id) { return clientes.stream().filter(c -> Objects.equals(c.getId(), id)).findFirst().orElse(null); }
    private Barbeiro procurarBarbeiro(long id) { return barbeiros.stream().filter(b -> Objects.equals(b.getId(), id)).findFirst().orElse(null); }
    private Servico procurarServico(long id) { return servicos.stream().filter(s -> Objects.equals(s.getId(), id)).findFirst().orElse(null); }

    private static String aspas(String s) {
        StringBuilder b = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> b.append("\\\"");
                case '\\' -> b.append("\\\\");
                case '\n' -> b.append("\\n");
                case '\r' -> b.append("\\r");
                case '\t' -> b.append("\\t");
                default -> { if (c < 32) b.append(String.format("\\u%04x", (int)c)); else b.append(c); }
            }
        }
        return b.append('"').toString();
    }
    private static void json(HttpExchange ex, int codigo, String texto) throws IOException {
        enviar(ex, codigo, "application/json; charset=utf-8", texto.getBytes(StandardCharsets.UTF_8));
    }
    private static void erro(HttpExchange ex, int codigo, String mensagem) throws IOException {
        json(ex, codigo, "{\"ok\":false,\"mensagem\":" + aspas(mensagem) + "}");
    }
    private static void enviar(HttpExchange ex, int codigo, String tipo, byte[] body) throws IOException {
        ex.getResponseHeaders().set("Content-Type", tipo);
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        ex.getResponseHeaders().set("Content-Security-Policy", "default-src 'self'; style-src 'self' 'unsafe-inline'; script-src 'self' 'unsafe-inline'");
        ex.sendResponseHeaders(codigo, body.length);
        try (var out = ex.getResponseBody()) { out.write(body); }
    }
}
