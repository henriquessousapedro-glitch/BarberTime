package br.com.barbertime.persistence;

import br.com.barbertime.model.Agendamento;
import br.com.barbertime.model.Barbeiro;
import br.com.barbertime.model.Cliente;
import br.com.barbertime.model.Servico;
import br.com.barbertime.model.StatusAgendamento;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Guarda clientes e agendamentos em arquivo binario local, sem dependencias externas.
 * Nao e um banco de dados: e armazenamento persistente para o prototipo academico.
 */
public final class PersistenciaLocal {
    private static final String VERSAO = "BARBERTIME-01";
    private static final int LIMITE_REGISTROS = 100_000;
    private final Path arquivo;

    public record Estado(List<Cliente> clientes, List<Agendamento> agendamentos) {}

    public PersistenciaLocal(Path arquivo) {
        this.arquivo = Objects.requireNonNull(arquivo).toAbsolutePath().normalize();
    }

    public Path getArquivo() { return arquivo; }

    public boolean existe() { return Files.exists(arquivo); }

    /** Escreve em arquivo temporario e so substitui o anterior quando finalizar. */
    public void salvar(List<Cliente> clientes, List<Agendamento> agendamentos) throws IOException {
        Objects.requireNonNull(clientes);
        Objects.requireNonNull(agendamentos);
        Path pasta = arquivo.getParent();
        Files.createDirectories(pasta);
        Path temporario = Files.createTempFile(pasta, "barbertime-", ".tmp");
        try {
            try (DataOutputStream saida = new DataOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(temporario)))) {
                saida.writeUTF(VERSAO);
                saida.writeInt(clientes.size());
                for (Cliente c : clientes) {
                    saida.writeLong(c.getId());
                    saida.writeUTF(c.getNome());
                    saida.writeUTF(c.getTelefone());
                }
                saida.writeInt(agendamentos.size());
                for (Agendamento a : agendamentos) {
                    saida.writeLong(a.getId());
                    saida.writeUTF(a.getDataHora().toString());
                    saida.writeUTF(a.getStatus().name());
                    saida.writeLong(a.getCliente().getId());
                    saida.writeLong(a.getBarbeiro().getId());
                    saida.writeLong(a.getServico().getId());
                }
            }
            try {
                Files.move(temporario, arquivo, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporario);
        }
    }

    /** Le os registros e reconstroi as referencias ao catalogo fixo de barbeiros/servicos. */
    public Estado carregar(List<Barbeiro> barbeiros, List<Servico> servicos) throws IOException {
        try (DataInputStream entrada = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(arquivo)))) {
            if (!VERSAO.equals(entrada.readUTF())) {
                throw new IOException("Formato do arquivo de dados nao reconhecido: " + arquivo);
            }
            int qtdClientes = quantidade(entrada.readInt());
            List<Cliente> clientes = new ArrayList<>();
            for (int i = 0; i < qtdClientes; i++) {
                clientes.add(new Cliente(entrada.readLong(), entrada.readUTF(), entrada.readUTF()));
            }
            int qtdAgendamentos = quantidade(entrada.readInt());
            List<Agendamento> agendamentos = new ArrayList<>();
            for (int i = 0; i < qtdAgendamentos; i++) {
                long id = entrada.readLong();
                LocalDateTime data = LocalDateTime.parse(entrada.readUTF());
                StatusAgendamento status = StatusAgendamento.valueOf(entrada.readUTF());
                long clienteId = entrada.readLong();
                long barbeiroId = entrada.readLong();
                long servicoId = entrada.readLong();
                Cliente c = clientes.stream().filter(x -> Objects.equals(x.getId(), clienteId)).findFirst().orElse(null);
                Barbeiro b = barbeiros.stream().filter(x -> Objects.equals(x.getId(), barbeiroId)).findFirst().orElse(null);
                Servico s = servicos.stream().filter(x -> Objects.equals(x.getId(), servicoId)).findFirst().orElse(null);
                if (c == null || b == null || s == null) {
                    throw new IOException("Dados incompletos: referencia inexistente no agendamento " + id);
                }
                agendamentos.add(new Agendamento(id, data, status, c, b, s));
            }
            if (entrada.read() != -1) {
                throw new IOException("Dados inesperados no final do arquivo: " + arquivo);
            }
            return new Estado(List.copyOf(clientes), List.copyOf(agendamentos));
        } catch (RuntimeException e) {
            throw new IOException("Arquivo de dados invalido: " + arquivo, e);
        }
    }

    private static int quantidade(int n) throws IOException {
        if (n < 0 || n > LIMITE_REGISTROS) throw new IOException("Quantidade de registros invalida: " + n);
        return n;
    }
}